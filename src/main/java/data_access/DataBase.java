package data_access;

import entities.Category;
import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import entities.Reply;
import entities.Review;
import entities.User;
import entities.UserType;
import org.apache.commons.lang3.tuple.Pair;
import org.sqlite.SQLiteConfig;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * SQLite database wrapper where all persisting data is stored.
 */
public class DataBase implements FoodTruckStorage, UserStorage, ReviewStorage {
    private static final String SCHEMA_RESOURCE = "/schema.sql";
    private static final String DEFAULT_TRUCK_NAME_PREFIX = "Food Truck ";
    private static final Location DEFAULT_TRUCK_LOCATION = new Location(43.6629, -79.3957);
    private final String path;

    private final SecureRandom random = new SecureRandom();

    /**
     * Creates a database wrapper for the given path.
     *
     * @param path of the sqlite db file.
     */
    public DataBase(final String path) {
        this.path = path;
    }

    /**
     * Creates the tables from schema.sql if they do not exist yet.
     * It is safe to call this method on every startup.
     */
    public void initialize() {
        System.out.println("DB path: " + Path.of(path).toAbsolutePath());

        final String schema;
        try (InputStream in = DataBase.class.getResourceAsStream(SCHEMA_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource " + SCHEMA_RESOURCE);
            }
            schema = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }

        try (
                Connection connection = DriverManager.getConnection(this.databaseUrl());
                Statement statement = connection.createStatement()
        ) {
            for (String sql : schema.split(";")) {
                if (!sql.isBlank()) {
                    statement.executeUpdate(sql);
                }
            }
        } catch (SQLException error) {
            throw new RuntimeException("Could not initialize database.", error);
        }
    }

    private String databaseUrl() {
        return String.format("jdbc:sqlite:%s", this.path);
    }

    /**
     * Fetches a {@code User} from the database by their username.
     *
     * @param username of the user to load
     * @return the matching {@code User}, or {@code null} if no user is found
     * @throws SQLException if a database access error occurs
     */
    public User getUser(String username) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT username, user_type FROM users WHERE username = ?"
            );
            statement.setString(1, username);
            ResultSet results = statement.executeQuery();

            // User doesn't exist
            if (!results.next()) {
                return null;
            }

            UserType userType = UserType.values()[results.getInt("user_type")];

            // use the stored username, which may differ in case from the one given
            return new User(results.getString("username"), userType);
        }
    }

    private Set<User> getAllUsers() throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT username, user_type FROM users"
            );
            ResultSet results = statement.executeQuery();

            Set<User> users = new HashSet<>();

            while (results.next()) {
                String username = results.getString("username");
                UserType userType = UserType.values()[results.getInt("user_type")];
                users.add(new User(username, userType));
            }

            return users;
        }
    }

    private String getTruckNameByOwner(User owner) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                     "SELECT name FROM food_trucks WHERE owner = ? COLLATE NOCASE"
            );

            statement.setString(1, owner.getUserName());

            try (ResultSet results = statement.executeQuery()) {
                // Owner has no truck
                if (!results.next()) {
                    return null;
                }
                return results.getString("name");
            }
        }
    }

    /**
     * Saves a new {@code User} to the database.
     * Does nothing if a user with this username already exists
     *
     * @param user the user to save
     * @param password the user's password
     * @return weather or not the user was inserted, no inserts if user already exists
     * @throws SQLException if a database access error occurs
     */
    public boolean storeUser(User user, String password) throws SQLException {
        final Pair<String, String> credentials = hashPassword(password);
        try (Connection connection = DriverManager.getConnection(this.databaseUrl())) {
            return insertUser(connection, user, credentials);
        }
    }

    private static boolean insertUser(Connection connection, User user, Pair<String, String> credentials)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO users (username, password, salt, user_type) VALUES (?, ?, ?, ?)"
                + " ON CONFLICT (username) DO NOTHING")) {
            statement.setString(1, user.getUserName());
            statement.setString(2, credentials.getLeft());
            statement.setString(3, credentials.getRight());
            statement.setInt(4, user.getUserType().ordinal());
            return statement.executeUpdate() != 0;
        }
    }

    /**
     * Saves a user and their truck together. Owners get a numbered name if theirs is blank or taken.
     *
     * @param user account to create
     * @param password submitted password
     * @param truckName preferred truck name, or empty for a numbered name
     * @return whether a new account was inserted
     */
    public boolean createAccount(User user, String password, String truckName) {
        final Pair<String, String> credentials = hashPassword(password);
        try (Connection connection = openAccountConnection()) {
            connection.setAutoCommit(false);
            try {
                final boolean created = insertUser(connection, user, credentials);
                if (created && user.getUserType() == UserType.OWNER) {
                    if (truckName.isBlank() || truckNameExists(connection, truckName)) {
                        insertDefaultTruck(connection, user.getUserName());
                    } else {
                        insertTruck(connection, truckName, user.getUserName(), DEFAULT_TRUCK_LOCATION);
                    }
                }
                connection.commit();
                return created;
            } catch (SQLException error) {
                connection.rollback();
                throw error;
            }
        } catch (SQLException error) {
            throw new IllegalStateException("Could not save the account.", error);
        }
    }

    /** Assigns a truck to each owner created before signup started provisioning trucks. */
    public void provisionMissingOwnerTrucks() {
        try (Connection connection = openAccountConnection()) {
            connection.setAutoCommit(false);
            try {
                final List<String> missingOwners = new ArrayList<>();
                final String missingOwnersQuery =
                        """
                        SELECT username FROM users
                        WHERE user_type = ? AND NOT EXISTS (
                            SELECT 1 FROM food_trucks WHERE owner = users.username COLLATE NOCASE
                        ) ORDER BY username
                        """;
                try (PreparedStatement statement = connection.prepareStatement(missingOwnersQuery)) {
                    statement.setInt(1, UserType.OWNER.ordinal());
                    try (ResultSet rows = statement.executeQuery()) {
                        while (rows.next()) {
                            missingOwners.add(rows.getString("username"));
                        }
                    }
                }
                for (String owner : missingOwners) {
                    insertDefaultTruck(connection, owner);
                }
                connection.commit();
            } catch (SQLException error) {
                connection.rollback();
                throw error;
            }
        } catch (SQLException error) {
            throw new IllegalStateException("Could not assign trucks to existing owners.", error);
        }
    }

    private Connection openAccountConnection() throws SQLException {
        final SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        // Reserve the write lock before reading names so concurrent signups cannot pick the same one.
        config.setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE);
        return DriverManager.getConnection(databaseUrl(), config.toProperties());
    }

    private static boolean truckNameExists(Connection connection, String name) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT 1 FROM food_trucks WHERE name = ?")) {
            statement.setString(1, name);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private static void insertDefaultTruck(Connection connection, String owner) throws SQLException {
        final Set<String> usedNames = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT name FROM food_trucks WHERE name LIKE ?")) {
            statement.setString(1, DEFAULT_TRUCK_NAME_PREFIX + "%");
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    usedNames.add(rows.getString("name"));
                }
            }
        }
        int number = 1;
        while (usedNames.contains(DEFAULT_TRUCK_NAME_PREFIX + number)) {
            number++;
        }
        insertTruck(connection, DEFAULT_TRUCK_NAME_PREFIX + number, owner, DEFAULT_TRUCK_LOCATION);
    }

    private Pair<String, String> hashPassword(String password) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);

        String saltStr = Base64.getEncoder().encodeToString(salt);
        String hashStr = hashWithSalt(password, salt);
        return Pair.of(hashStr, saltStr);
    }

    private String hashWithSalt(String password, byte[] salt) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            messageDigest.update(salt);
            byte[] hash = messageDigest.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException error) {
            throw new AssertionError("SHA-256 needed for the program");
        }
    }

    /**
     * Checks a password against the stored hash for the given user.
     *
     * @param username the user to check, matched case-insensitively
     * @param password the password to check
     * @return true if the user exists and the password matches, false otherwise
     * @throws SQLException if a database access error occurs
     */
    public boolean verifyPassword(String username, String password) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT password, salt FROM users WHERE username = ?"
            );
            statement.setString(1, username);
            ResultSet results = statement.executeQuery();

            // User doesn't exist
            if (!results.next()) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(results.getString("salt"));
            String storedHash = results.getString("password");
            return MessageDigest.isEqual(
                    storedHash.getBytes(StandardCharsets.UTF_8),
                    hashWithSalt(password, salt).getBytes(StandardCharsets.UTF_8));
        }
    }

    /**
     * Fetches the {@code Location} from the database by the truck's name.
     *
     * @param truckName of the location to load
     * @return the matching {@code Location}, or {@code null} if no food truck is found
     * @throws SQLException if a database access error occurs
     */
    public Location getTruckLocation(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT latitude, longitude FROM food_trucks WHERE name = ?"
            );
            statement.setString(1, truckName);
            ResultSet locationResults = statement.executeQuery();

            // Truck doesn't exist
            if (!locationResults.next()) {
                return null;
            }

            double latitude = locationResults.getDouble("latitude");
            double longitude = locationResults.getDouble("longitude");
            return new Location(latitude, longitude);
        }
    }

    private String getTruckOwner(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT owner FROM food_trucks WHERE name = ?"
            );
            statement.setString(1, truckName);
            ResultSet results = statement.executeQuery();

            // Truck doesn't exist
            if (!results.next()) {
                return null;
            }

            return results.getString("owner");
        }
    }

    private Reply getReply(int reviewId) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT response, time_posted FROM replies WHERE review_id = ?"
            );
            statement.setInt(1, reviewId);
            ResultSet results = statement.executeQuery();

            // No reply
            if (!results.next()) {
                return null;
            }

            String response = results.getString("response");
            int epochSeconds = results.getInt("time_posted");

            LocalDateTime datePosted = Instant.ofEpochSecond(epochSeconds)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            return new Reply(response, datePosted);
        }
    }

    private void storeReply(int reviewId, Reply reply) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO replies (review_id, response, time_posted) VALUES (?, ?, ?)"
            );
            statement.setInt(1, reviewId);
            statement.setString(2, reply.getText());
            LocalDateTime timeStamp = reply.getTimestamp();
            statement.setInt(3, (int) timeStamp.atZone(ZoneId.systemDefault()).toEpochSecond());
            statement.executeUpdate();
        }
    }

    private Map<Category, Integer> getRatings(int reviewId) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT rating, category FROM ratings WHERE review_id = ?"
            );
            statement.setInt(1, reviewId);
            ResultSet results = statement.executeQuery();

            Map<Category, Integer> ratingMap = new HashMap<>();
            while (results.next()) {
                Category category = Category.valueOf(results.getString("category"));
                Integer rating = results.getInt("rating");
                ratingMap.put(category, rating);
            }

            return ratingMap;
        }
    }

    private void storeRatings(int reviewId, Map<Category, Integer> ratings) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            insertReviewRatings(connection, reviewId, ratings);
        }
    }

    private List<Review> getTruckReviews(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT id, in_app_author, out_app_author, text_review, time_posted"
                            + " FROM reviews"
                            + " WHERE associated_truck = ?"
                            + " ORDER BY time_posted DESC"
            );
            statement.setString(1, truckName);
            ResultSet results = statement.executeQuery();

            List<Review> reviews = new ArrayList<>();
            while (results.next()) {
                int reviewId = results.getInt("id");
                String inAppAuthor = results.getString("in_app_author");
                String outAppAuthor = results.getString("out_app_author");
                String textReview = results.getString("text_review");
                int epochSeconds = results.getInt("time_posted");
                LocalDateTime datePosted = Instant.ofEpochSecond(epochSeconds)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime();

                reviews.add(new Review(
                        getUser(inAppAuthor),
                        outAppAuthor,
                        getRatings(reviewId),
                        textReview,
                        List.of(),
                        getReply(reviewId),
                        datePosted
                ));
            }

            return reviews;
        }
    }

    @Override
    public synchronized List<Review> findReviews(String truckName) {
        try {
            return List.copyOf(getTruckReviews(truckName));
        } catch (SQLException error) {
            throw new RuntimeException("Could not load reviews from the database.", error);
        }
    }

    @Override
    public synchronized void saveReview(String truckName, Review review) {
        if (review.isImported()) {
            throw new IllegalArgumentException("Only in-app reviews can be posted here.");
        }
        try (Connection connection = DriverManager.getConnection(this.databaseUrl())) {
            enableForeignKeys(connection);
            connection.setAutoCommit(false);
            try {
                final String insert = "INSERT INTO reviews "
                        + "(in_app_author, out_app_author, associated_truck, text_review, time_posted)"
                        + " VALUES (?, NULL, ?, ?, ?)";
                int reviewId;
                try (PreparedStatement statement = connection.prepareStatement(
                        insert, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, review.getAuthorName());
                    statement.setString(2, truckName);
                    statement.setString(3, review.getText());
                    statement.setLong(4, toEpochSeconds(review.getTimePosted()));
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (keys.next()) {
                            reviewId = keys.getInt(1);
                        } else {
                            try (java.sql.Statement idStatement = connection.createStatement();
                                    ResultSet id = idStatement.executeQuery(
                                            "SELECT last_insert_rowid()")) {
                                if (!id.next()) {
                                    throw new SQLException("SQLite did not return a review id.");
                                }
                                reviewId = id.getInt(1);
                            }
                        }
                    }
                }
                insertReviewRatings(connection, reviewId, review.getRatings());
                connection.commit();
            } catch (SQLException error) {
                connection.rollback();
                throw error;
            }
        } catch (SQLException error) {
            throw new RuntimeException("Could not save the review to the database.", error);
        }
    }

    @Override
    public synchronized void updateReview(String truckName, Review review) {
        if (review.isImported()) {
            throw new IllegalArgumentException("Imported reviews cannot be edited.");
        }
        try (Connection connection = DriverManager.getConnection(this.databaseUrl())) {
            enableForeignKeys(connection);
            connection.setAutoCommit(false);
            try {
                final int reviewId = findInAppReviewId(connection, truckName,
                        review.getAuthorName());
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE reviews SET text_review = ? WHERE id = ?")) {
                    statement.setString(1, review.getText());
                    statement.setInt(2, reviewId);
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM ratings WHERE review_id = ?")) {
                    statement.setInt(1, reviewId);
                    statement.executeUpdate();
                }
                insertReviewRatings(connection, reviewId, review.getRatings());
                connection.commit();
            } catch (SQLException error) {
                connection.rollback();
                throw error;
            }
        } catch (SQLException error) {
            throw new RuntimeException("Could not update the review in the database.", error);
        }
    }

    private static void insertReviewRatings(Connection connection, int reviewId,
                                            Map<Category, Integer> ratings) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO ratings (review_id, rating, category) VALUES (?, ?, ?)")) {
            for (Map.Entry<Category, Integer> rating : ratings.entrySet()) {
                statement.setInt(1, reviewId);
                statement.setInt(2, rating.getValue());
                statement.setString(3, rating.getKey().name());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static int findInAppReviewId(Connection connection, String truckName,
                                         String authorName) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM reviews WHERE associated_truck = ? AND in_app_author = ? "
                        + "ORDER BY id DESC LIMIT 1")) {
            statement.setString(1, truckName);
            statement.setString(2, authorName);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("The review to edit was not found.");
                }
                return result.getInt("id");
            }
        }
    }

    private static long toEpochSeconds(LocalDateTime time) {
        return time.atZone(ZoneId.systemDefault()).toEpochSecond();
    }

    private static void enableForeignKeys(Connection connection) throws SQLException {
        try (java.sql.Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
    }

    private void storeReviews(String truckName, List<Review> reviews) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO reviews "
                            + "(in_app_author, out_app_author, associated_truck, text_review, time_posted)"
                            + " VALUES (?, ?, ?, ?, ?)"
            );

            for (Review review : reviews) {
                if (review.isImported()) {
                    statement.setString(1, null);
                    statement.setString(2, review.getAuthorName());
                } else {
                    statement.setString(1, review.getAuthorName());
                    statement.setString(2, null);
                }

                statement.setString(3, truckName);
                statement.setString(4, review.getText());
                statement.setInt(5, (int) review.getTimePosted()
                        .atZone(ZoneId.systemDefault())
                        .toEpochSecond());
                statement.executeUpdate();

                ResultSet key = statement.getGeneratedKeys();
                if (key.next()) {
                    int reviewId = key.getInt(1);
                    storeRatings(reviewId, review.getRatings());

                    if (review.getReply() != null) {
                        storeReply(reviewId, review.getReply());
                    }
                }
            }
        }
    }

    private List<MenuItem> getMenu(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT name, description, price FROM menu_items WHERE truck_name = ?"
            );
            statement.setString(1, truckName);
            ResultSet results = statement.executeQuery();

            List<MenuItem> menu = new ArrayList<>();
            while (results.next()) {
                String name = results.getString("name");
                String description = results.getString("description");
                BigDecimal price = BigDecimal.valueOf(results.getInt("price"), 2);
                menu.add(new MenuItem(name, description, price));
            }

            return menu;
        }
    }

    private void storeMenu(String truckName, List<MenuItem> menu) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO menu_items (truck_name, name, description, price)"
                            + " VALUES (?, ?, ?, ?)"
            );
            for (MenuItem item : menu) {
                statement.setString(1, truckName);
                statement.setString(2, item.getName());
                statement.setString(3, item.getDescription());
                statement.setInt(4, item.getPrice().movePointRight(2).intValue());
                statement.executeUpdate();
            }
        }
    }

    private List<String> getTruckCuisines(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT cuisine_type FROM cuisines WHERE truck_name = ?"
            );
            statement.setString(1, truckName);
            ResultSet results = statement.executeQuery();

            List<String> cuisines = new ArrayList<>();
            while (results.next()) {
                String cuisine = results.getString("cuisine_type");
                cuisines.add(cuisine);
            }

            return cuisines;
        }
    }

    private void storeCuisines(String truckName, List<String> cuisines) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO cuisines (truck_name, cuisine_type) VALUES (?, ?)"
            );
            for (String cuisineType : cuisines) {
                statement.setString(1, truckName);
                statement.setString(2, cuisineType);
                statement.executeUpdate();
            }
        }
    }

    private FoodTruck getTruck(String truckName) throws SQLException {
        String owner = getTruckOwner(truckName);
        Location location = getTruckLocation(truckName);
        List<String> cuisines = getTruckCuisines(truckName);

        if (owner == null) {
            return null;
        }

        FoodTruck foodTruck = new FoodTruck(truckName, location, cuisines, new ArrayList<>());

        for (Review review : getTruckReviews(truckName)) {
            foodTruck.addReview(review);
        }

        for (MenuItem menuItem : getMenu(truckName)) {
            foodTruck.addMenuItem(menuItem);
        }

        return foodTruck;
    }

    private void deleteTruck(FoodTruck truck) throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        try (Connection connection = DriverManager.getConnection(this.databaseUrl(), config.toProperties());) {
            PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM food_trucks WHERE name = ?"
            );
            statement.setString(1, truck.getName());
            statement.executeUpdate();
        }
    }

    private boolean storeTruck(FoodTruck truck, User owner) throws SQLException {

        if (owner.getUserType() != UserType.OWNER) {
            return false;
        }

        try (Connection connection = DriverManager.getConnection(this.databaseUrl())) {
            insertTruck(connection, truck.getName(), owner.getUserName(), truck.getLocation());
        }


        storeMenu(truck.getName(), truck.getMenu());
        storeReviews(truck.getName(), truck.getReviews());
        storeCuisines(truck.getName(), truck.getCuisineType());

        return true;
    }

    private static void insertTruck(Connection connection, String name, String owner, Location location)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO food_trucks (name, owner, latitude, longitude) VALUES (?, ?, ?, ?)")) {
            statement.setString(1, name);
            statement.setString(2, owner);
            statement.setDouble(3, location.getLatitude());
            statement.setDouble(4, location.getLongitude());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("The truck was not inserted.");
            }
        }
    }

    @Override
    public boolean saveFoodTruck(FoodTruck truck, User owner) {
        try {
            if (getUser(owner.getUserName()) == null) {
                return false;
            }
            final String existingTruck = getTruckNameByOwner(owner);
            if (existingTruck != null && !existingTruck.equalsIgnoreCase(truck.getName())) {
                return false;
            }

            deleteTruck(truck);
            return storeTruck(truck, owner);
        } catch (SQLException error) {
            throw new RuntimeException("Database access failed.", error);
        }
    }

    @Override
    public void deleteFoodTruck(FoodTruck truck) {
        try {
            deleteTruck(truck);
        } catch (SQLException error) {
            throw new RuntimeException("Database access failed.", error);
        }
    }

    @Override
    public FoodTruck loadFoodTruck(String name) {
        try {
            return getTruck(name);
        } catch (SQLException error) {
            throw new RuntimeException("Database access failed.", error);
        }
    }

    @Override
    public Set<Pair<FoodTruck, User>> loadAllTrucks() {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT name, owner FROM food_trucks"
            );

            Set<Pair<FoodTruck, User>> truckOwnerPairs = new HashSet<>();

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    FoodTruck truck = getTruck(results.getString("name"));
                    User owner = getUser(results.getString("owner"));
                    truckOwnerPairs.add(Pair.of(truck, owner));
                }
            }

            return truckOwnerPairs;
        } catch (SQLException error) {
            throw new RuntimeException("Database access failed.", error);
        }
    }

    @Override
    public FoodTruck getTruckByOwner(User owner) {
        try {
            String truckName = getTruckNameByOwner(owner);
            return getTruck(truckName);
        } catch (SQLException error) {
            throw new RuntimeException("Database access failed.", error);
        }
    }

    @Override
    public boolean newUser(User user, String password) {
        try {
            return storeUser(user, password);
        } catch (SQLException error) {
            throw new RuntimeException("Database access failed.", error);
        }
    }

    @Override
    public User loadUser(String username) {
        try {
            return getUser(username);
        } catch (SQLException error) {
            throw new RuntimeException("Database access failed.", error);
        }
    }

    @Override
    public boolean checkPassword(String username, String password) {
        try {
            return verifyPassword(username, password);
        } catch (SQLException error) {
            throw new RuntimeException("Database access failed.", error);
        }
    }
}
