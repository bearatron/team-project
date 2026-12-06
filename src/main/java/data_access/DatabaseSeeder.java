package data_access;

import entities.Category;
import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import entities.Reply;
import entities.Review;
import entities.ReviewSource;
import entities.User;
import entities.UserType;
import org.apache.commons.lang3.tuple.Pair;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Fills the database with sample data read from CSV resources: users, food trucks
 * (with their cuisines), menu items, reviews (with their ratings) and replies.
 * It is meant for development and demos only.
 *
 * <p>Each CSV's first line names its columns, which may be in any order,
 * and every following non-blank line is one record. Lists within a value are separated
 * by semicolons and may be left empty. A value containing a comma must be wrapped in double
 * quotes, e.g. {@code "Cheap, fast and tasty."}; inside quotes, write a double quote as two
 * double quotes ({@code ""}). Each record must fit on one line. Spaces around unquoted
 * values are ignored; spaces inside quotes are kept.
 *
 *
 * <p>{@link #seed()} skips trucks that are already stored, along with their menu items,
 * reviews and replies, so it is safe to call on every startup and won't overwrite changes
 * made through the app.
 *
 * <p>{@link #clearFoodTrucks()} removes existing data so it can be seeded again, and
 * should only run when requested.
 *
 * <p>The seeder writes only through {@link UserStorage} and {@link FoodTruckStorage},
 * so it works with any storage that implements them.
 */
public class DatabaseSeeder {
    private static final String SEED_PASSWORD = "password";

    private final UserStorage userStorage;
    private final FoodTruckStorage foodTruckStorage;
    private final SeedFiles files;

    /**
     * The classpath resources of the CSVs to seed from.
     *
     * @param users the users CSV, e.g. "/seed_data/users.csv"
     * @param foodTrucks the food trucks CSV
     * @param menuItems the menu items CSV
     * @param reviews the reviews CSV
     * @param replies the replies CSV
     */
    public record SeedFiles(String users, String foodTrucks, String menuItems,
                            String reviews, String replies) {

        /**
         * Returns the standard file names inside a resource directory: users.csv,
         * food_trucks.csv, menu_items.csv, reviews.csv and replies.csv.
         *
         * @param directory the resource directory, e.g. "/seed_data/"
         * @return the seed files in that directory
         */
        public static SeedFiles inDirectory(String directory) {
            final String prefix = directory.endsWith("/") ? directory : directory + "/";
            return new SeedFiles(prefix + "users.csv", prefix + "food_trucks.csv",
                    prefix + "menu_items.csv", prefix + "reviews.csv", prefix + "replies.csv");
        }
    }

    /**
     * Creates a seeder that writes to the given storages.
     *
     * @param userStorage the storage to add the users to
     * @param foodTruckStorage the storage to add the trucks to
     * @param files the CSVs to read
     */
    public DatabaseSeeder(UserStorage userStorage, FoodTruckStorage foodTruckStorage,
                          SeedFiles files) {
        this.userStorage = userStorage;
        this.foodTruckStorage = foodTruckStorage;
        this.files = files;
    }

    /**
     * Deletes every food truck in the storage, along with its menu, cuisines and reviews.
     * Users are kept, since UserStorage has no way to delete them.
     */
    public void clearFoodTrucks() {
        for (Pair<FoodTruck, User> truckOwnerPair : foodTruckStorage.loadAllTrucks()) {
            if (truckOwnerPair.getLeft() != null) {
                foodTruckStorage.deleteFoodTruck(truckOwnerPair.getLeft());
            }
        }
    }

    /**
     * Seeds every CSV. Users that already exist are left alone. Trucks that are already
     * stored are skipped together with their menu items, reviews and replies, so that
     * changes made since are not overwritten. Each new truck is built in full and then
     * saved once.
     *
     * @throws IllegalStateException if a CSV is missing or malformed, or refers to a
     *     truck, user or review that does not exist
     */
    public void seed() {
        seedUsers();

        final SeedBatch batch = new SeedBatch();
        seedFoodTrucks(batch);
        seedMenuItems(batch);
        seedReviews(batch);
        seedReplies(batch);

        for (Pair<FoodTruck, User> truckOwnerPair : batch.newTrucks.values()) {
            foodTruckStorage.saveFoodTruck(truckOwnerPair.getLeft(), truckOwnerPair.getRight());
        }
    }

    /**
     * Adds every user in the users CSV, leaving existing users unchanged.
     * Every seeded user's password is {@value #SEED_PASSWORD}.
     */
    private void seedUsers() {
        for (CsvRow row : readCsv(files.users())) {
            final User user = new User(row.get("username"),
                    row.getEnum("user_type", UserType.class));
            // returns false if the user already exists, which is fine
            userStorage.newUser(user, SEED_PASSWORD);
        }
    }

    /**
     * Builds each truck in the food trucks CSV that is not stored yet, with its cuisines.
     */
    private void seedFoodTrucks(SeedBatch batch) {
        for (CsvRow row : readCsv(files.foodTrucks())) {
            final String truckName = row.get("name");
            if (!batch.truckNames.add(truckName)) {
                throw row.error("truck '" + truckName + "' is listed more than once");
            }
            if (foodTruckStorage.loadFoodTruck(truckName) != null) {
                continue;
            }

            final User owner = userStorage.loadUser(row.get("owner"));
            if (owner == null || owner.getUserType() != UserType.OWNER) {
                throw row.error("owner '" + row.get("owner") + "' is not an OWNER in "
                        + files.users());
            }

            final Location location = new Location(
                    row.getDouble("latitude"), row.getDouble("longitude"));
            final FoodTruck truck = new FoodTruck(truckName, location,
                    row.getList("cuisines"), List.of());
            batch.newTrucks.put(truckName, Pair.of(truck, owner));
        }
    }

    /**
     * Adds each menu item in the menu items CSV to its truck, if that truck is new.
     */
    private void seedMenuItems(SeedBatch batch) {
        for (CsvRow row : readCsv(files.menuItems())) {
            final FoodTruck truck = batch.newTruckFor(row);
            if (truck == null) {
                continue;
            }

            try {
                truck.addMenuItem(new MenuItem(row.get("name"),
                        row.getOptional("description"), row.getDecimal("price")));
            } catch (IllegalArgumentException | NullPointerException error) {
                throw row.error(error.getMessage(), error);
            }
        }
    }

    /**
     * Adds each review in the reviews CSV, with its ratings, to its truck, if that truck
     * is new.
     */
    private void seedReviews(SeedBatch batch) {
        for (CsvRow row : readCsv(files.reviews())) {
            final String reviewId = row.get("id");
            if (!batch.reviewIds.add(reviewId)) {
                throw row.error("review id '" + reviewId + "' is used more than once");
            }
            final FoodTruck truck = batch.newTruckFor(row);
            if (truck == null) {
                continue;
            }

            final ReviewSource source = row.getEnum("source", ReviewSource.class);
            final Map<Category, Integer> ratings = new EnumMap<>(Category.class);
            for (Category category : Category.values()) {
                final Integer score = row.getOptionalInt(category.name().toLowerCase(Locale.ROOT));
                if (score != null) {
                    ratings.put(category, score);
                }
            }
            final String text = row.getOptional("text");
            final LocalDateTime timePosted = row.getDateTime("time_posted");

            final Review review;
            try {
                if (source == ReviewSource.APP) {
                    final User author = userStorage.loadUser(row.get("author"));
                    if (author == null) {
                        throw row.error("author '" + row.get("author") + "' is not in "
                                + files.users());
                    }
                    review = Review.fromInApp(author, ratings, text, List.of(), timePosted);
                } else {
                    review = Review.fromGoogleMaps(row.get("author"), ratings, text,
                            List.of(), timePosted);
                }
            } catch (IllegalArgumentException | NullPointerException error) {
                throw row.error(error.getMessage(), error);
            }

            truck.addReview(review);
            batch.newReviews.put(reviewId, review);
        }
    }

    /**
     * Sets each reply in the replies CSV on its review, if that review's truck is new.
     */
    private void seedReplies(SeedBatch batch) {
        for (CsvRow row : readCsv(files.replies())) {
            final String reviewId = row.get("review_id");
            if (!batch.reviewIds.contains(reviewId)) {
                throw row.error("review id '" + reviewId + "' is not in " + files.reviews());
            }
            final Review review = batch.newReviews.get(reviewId);
            if (review == null) {
                continue;
            }

            try {
                review.setReply(new Reply(row.get("text"), row.getDateTime("time_posted")));
            } catch (IllegalArgumentException | IllegalStateException
                     | NullPointerException error) {
                throw row.error(error.getMessage(), error);
            }
        }
    }

    /**
     * What one call to {@link #seed()} has read so far.
     */
    private static final class SeedBatch {
        /** Every truck name in the food trucks CSV, whether or not it is new. */
        private final Set<String> truckNames = new HashSet<>();
        /** The trucks that are not stored yet, with their owners, by name. */
        private final Map<String, Pair<FoodTruck, User>> newTrucks = new LinkedHashMap<>();
        /** Every review id in the reviews CSV, whether or not its truck is new. */
        private final Set<String> reviewIds = new HashSet<>();
        /** The reviews of new trucks, by their CSV id. */
        private final Map<String, Review> newReviews = new HashMap<>();

        /**
         * Returns the new truck named in the row's {@code truck} column, or {@code null}
         * if that truck is already stored.
         *
         * @throws IllegalStateException if the truck is not in the food trucks CSV
         */
        private FoodTruck newTruckFor(CsvRow row) {
            final String truckName = row.get("truck");
            if (!truckNames.contains(truckName)) {
                throw row.error("truck '" + truckName + "' is not in the food trucks CSV");
            }
            final Pair<FoodTruck, User> truckOwnerPair = newTrucks.get(truckName);
            return truckOwnerPair == null ? null : truckOwnerPair.getLeft();
        }
    }

    /**
     * Reads every non-blank row of a CSV resource, using its first line as the column names.
     */
    private static List<CsvRow> readCsv(String resource) {
        try (InputStream in = DatabaseSeeder.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource " + resource);
            }
            final BufferedReader reader =
                    new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

            final String header = reader.readLine();
            if (header == null) {
                throw new IllegalStateException(resource + " is empty");
            }
            final List<String> columns = splitLine(header, resource, 1);

            final List<CsvRow> rows = new ArrayList<>();
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                final List<String> values = splitLine(line, resource, lineNumber);
                if (values.size() != columns.size()) {
                    throw new IllegalStateException(resource + " line " + lineNumber
                            + ": expected " + columns.size() + " values");
                }
                final Map<String, String> byColumn = new HashMap<>();
                for (int i = 0; i < columns.size(); i++) {
                    byColumn.put(columns.get(i), values.get(i));
                }
                rows.add(new CsvRow(resource, lineNumber, byColumn));
            }

            return rows;
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    /**
     * Splits one CSV line into its values. A value may be wrapped in double quotes so it can
     * contain commas, and a doubled quote inside quotes stands for one quote. Unquoted values
     * are trimmed; quoted values are kept exactly as written between the quotes.
     *
     * @throws IllegalStateException if a quote is not closed, or a closing quote is followed
     *     by anything other than a comma or spaces
     */
    private static List<String> splitLine(String line, String resource, int lineNumber) {
        final List<String> values = new ArrayList<>();
        int i = 0;
        while (true) {
            while (i < line.length() && line.charAt(i) == ' ') {
                i++;
            }

            final StringBuilder value = new StringBuilder();
            if (i < line.length() && line.charAt(i) == '"') {
                i++;
                boolean closed = false;
                while (i < line.length()) {
                    final char c = line.charAt(i);
                    i++;
                    if (c != '"') {
                        value.append(c);
                    } else if (i < line.length() && line.charAt(i) == '"') {
                        value.append('"');
                        i++;
                    } else {
                        closed = true;
                        break;
                    }
                }
                if (!closed) {
                    throw new IllegalStateException(resource + " line " + lineNumber
                            + ": a quoted value is missing its closing quote");
                }
                while (i < line.length() && line.charAt(i) == ' ') {
                    i++;
                }
                if (i < line.length() && line.charAt(i) != ',') {
                    throw new IllegalStateException(resource + " line " + lineNumber
                            + ": unexpected text after a closing quote");
                }
                values.add(value.toString());
            } else {
                while (i < line.length() && line.charAt(i) != ',') {
                    value.append(line.charAt(i));
                    i++;
                }
                values.add(value.toString().trim());
            }

            if (i >= line.length()) {
                return values;
            }
            // skip the comma
            i++;
        }
    }

    /**
     * One row of a CSV file, with its values looked up by column name.
     *
     * @param resource the CSV the row came from, for error messages
     * @param lineNumber the row's line number, for error messages
     * @param values the row's values keyed by column name
     */
    private record CsvRow(String resource, int lineNumber, Map<String, String> values) {

        String get(String column) {
            final String value = values.get(column);
            if (value == null) {
                throw new IllegalStateException(resource + " has no '" + column + "' column");
            }
            return value;
        }

        /** Returns the value, or {@code null} if it is blank. */
        String getOptional(String column) {
            final String value = get(column);
            return value.isEmpty() ? null : value;
        }

        double getDouble(String column) {
            try {
                return Double.parseDouble(get(column));
            } catch (NumberFormatException error) {
                throw notA("number", column, error);
            }
        }

        /** Returns the whole number in the column, or {@code null} if it is blank. */
        Integer getOptionalInt(String column) {
            final String value = getOptional(column);
            if (value == null) {
                return null;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException error) {
                throw notA("whole number", column, error);
            }
        }

        BigDecimal getDecimal(String column) {
            try {
                return new BigDecimal(get(column));
            } catch (NumberFormatException error) {
                throw notA("number", column, error);
            }
        }

        /** Parses a date and time such as {@code 2026-11-03T12:15}. */
        LocalDateTime getDateTime(String column) {
            try {
                return LocalDateTime.parse(get(column));
            } catch (DateTimeParseException error) {
                throw notA("date and time like 2026-11-03T12:15", column, error);
            }
        }

        /** Parses an enum constant by name, ignoring case. */
        <E extends Enum<E>> E getEnum(String column, Class<E> type) {
            try {
                return Enum.valueOf(type, get(column).toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException error) {
                throw error("'" + column + "' must be one of "
                        + Arrays.toString(type.getEnumConstants()), error);
            }
        }

        /** Splits a semicolon-separated value, ignoring empty entries. */
        List<String> getList(String column) {
            return Arrays.stream(get(column).split(";"))
                    .map(String::trim)
                    .filter(item -> !item.isEmpty())
                    .toList();
        }

        IllegalStateException error(String message) {
            return new IllegalStateException(resource + " line " + lineNumber + ": " + message);
        }

        IllegalStateException error(String message, Throwable cause) {
            return new IllegalStateException(
                    resource + " line " + lineNumber + ": " + message, cause);
        }

        private IllegalStateException notA(String kind, String column, Throwable cause) {
            return error("'" + column + "' is not a " + kind, cause);
        }
    }
}
