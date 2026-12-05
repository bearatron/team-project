package data_access;

import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Seeds the database with sample food trucks and their owners
 *
 * <p>The first line of the CSV names the columns, which may be in any order.
 * The truck CSV needs the columns {@code name, owner, latitude, longitude, cuisines}.
 * Cuisines are separated by semicolons and may be left empty. Values must not contain commas.
 */
public class DatabaseSeeder {
    private static final String SEED_PASSWORD = "password";

    private final UserStorage userStorage;
    private final FoodTruckStorage foodTruckStorage;
    private final String truckResource;

    /**
     * Creates a seeder that writes to the given storages.
     *
     * @param userStorage the storage to add the owners to
     * @param foodTruckStorage the storage to add the trucks to
     * @param truckResource the classpath resource of the truck CSV, e.g. "/food_trucks.csv"
     */
    public DatabaseSeeder(UserStorage userStorage, FoodTruckStorage foodTruckStorage,
                          String truckResource) {
        this.userStorage = userStorage;
        this.foodTruckStorage = foodTruckStorage;
        this.truckResource = truckResource;
    }

    /**
     * Saves each truck in the CSV and its owner, skipping trucks that are already stored
     * so that reviews and menu items added since are not overwritten.
     *
     * @throws IllegalStateException if the CSV is missing or malformed
     */
    public void seed() {
        for (CsvRow row : readCsv(truckResource)) {
            final String truckName = row.get("name");
            if (foodTruckStorage.loadFoodTruck(truckName) != null) {
                continue;
            }

            final User owner = new User(row.get("owner"), UserType.OWNER);
            // returns false if the owner already exists, which is fine
            userStorage.newUser(owner, SEED_PASSWORD);

            final Location location = new Location(
                    row.getDouble("latitude"), row.getDouble("longitude"));
            final FoodTruck truck = new FoodTruck(truckName, location,
                    row.getList("cuisines"), List.of());
            foodTruckStorage.saveFoodTruck(truck, owner);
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
            final String[] columns = header.split(",", -1);

            final List<CsvRow> rows = new ArrayList<>();
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                final String[] values = line.split(",", -1);
                if (values.length != columns.length) {
                    throw new IllegalStateException(resource + " line " + lineNumber
                            + ": expected " + columns.length + " values");
                }
                final Map<String, String> byColumn = new HashMap<>();
                for (int i = 0; i < columns.length; i++) {
                    byColumn.put(columns[i].trim(), values[i].trim());
                }
                rows.add(new CsvRow(resource, lineNumber, byColumn));
            }

            return rows;
        } catch (IOException error) {
            throw new UncheckedIOException(error);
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

        double getDouble(String column) {
            try {
                return Double.parseDouble(get(column));
            } catch (NumberFormatException error) {
                throw new IllegalStateException(resource + " line " + lineNumber
                        + ": '" + column + "' is not a number", error);
            }
        }

        /** Splits a semicolon-separated value, ignoring empty entries. */
        List<String> getList(String column) {
            return Arrays.stream(get(column).split(";"))
                    .map(String::trim)
                    .filter(item -> !item.isEmpty())
                    .toList();
        }
    }
}
