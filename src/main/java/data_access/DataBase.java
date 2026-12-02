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
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * SQLite database wrapper where all persisting data is stored.
 */
public class DataBase {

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
                    "SELECT user_type FROM users WHERE username = ?"
            );
            statement.setString(1, username);
            ResultSet results = statement.executeQuery();

            // User doesn't exist
            if (!results.next()) {
                return null;
            }

            UserType userType = UserType.values()[results.getInt("user_type")];

            return new User(username, userType);
        }
    }

    /**
     * Saves a new {@code User} to the database.
     *
     * @param user the user to save
     * @param password the user's password
     * @throws SQLException if a database access error occurs
     */
    public void storeUser(User user, String password) throws SQLException {
        Pair<String, String> hashSaltPair = hashPassword(password);
        String hashedPassword = hashSaltPair.getLeft();
        String salt = hashSaltPair.getRight();

        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO users (username, password, salt, user_type) VALUES (?, ?, ?, ?)"
            );
            statement.setString(1, user.getUserName());
            statement.setString(2, hashedPassword);
            statement.setString(3, salt);
            statement.setInt(4, user.getUserType().ordinal());
            statement.executeUpdate();
        }
    }

    private Pair<String, String> hashPassword(String password) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);

        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            messageDigest.update(salt);
            byte[] hash = messageDigest.digest(password.getBytes());

            String saltStr = Base64.getEncoder().encodeToString(salt);
            String hashStr = Base64.getEncoder().encodeToString(hash);
            return Pair.of(hashStr, saltStr);
        } catch (NoSuchAlgorithmException error) {
            throw new AssertionError("SHA-256 needed for the program");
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
                    "SELECT response, time_posted FROM replys WHERE review_id = ?"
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

    private void deleteReplys(int reviewId) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM replys WHERE review_id = ?"
            );
            statement.setInt(1, reviewId);
            statement.executeUpdate();
        }
    }

    private void storeReplys(int reviewId, List<Reply> replys) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO replys (review_id, response, time_posted) VALUES (?, ?, ?)"
            );
            for (Reply reply : replys) {
                statement.setInt(1, reviewId);
                statement.setString(2, reply.getText());
                LocalDateTime timeStamp = reply.getTimestamp();
                statement.setInt(3, (int) timeStamp.atZone(ZoneId.systemDefault()).toEpochSecond());
                statement.executeUpdate();
            }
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

    private void deleteRatings(int reviewId) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM ratings WHERE review_id = ?"
            );
            statement.setInt(1, reviewId);
            statement.executeUpdate();
        }
    }

    private void storeRatings(int reviewId, Map<Category, Integer> ratings) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO ratings (review_id, rating, category) VALUES (?, ?, ?)"
            );
            for (Map.Entry<Category, Integer> rating : ratings.entrySet()) {
                statement.setInt(1, reviewId);
                statement.setInt(2, rating.getValue());
                statement.setString(3, rating.getKey().toString());
                statement.executeUpdate();
            }
        }
    }

    private List<Review> getTruckReviews(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT id, author, text_review, outside_review, time_posted"
                            + " FROM reviews"
                            + " WHERE associated_truck = ?"
                            + " ORDER BY time_posted DESC"
            );
            statement.setString(1, truckName);
            ResultSet results = statement.executeQuery();

            List<Review> reviews = new ArrayList<>();
            while (results.next()) {
                int reviewId = results.getInt("id");
                String author = results.getString("author");
                String textReview = results.getString("text_review");
                boolean outSideReview = results.getBoolean("outside_review");
                int epochSeconds = results.getInt("time_posted");
                LocalDateTime datePosted = Instant.ofEpochSecond(epochSeconds)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime();

                reviews.add(new Review(
                        outSideReview ? null : getUser(author),
                        outSideReview ? author : null,
                        getRatings(reviewId),
                        textReview,
                        new ArrayList<>(),
                        getReply(reviewId),
                        datePosted
                ));
            }

            return reviews;
        }
    }

    private void deleteReviews(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statementDeleteRelated = connection.prepareStatement(
                    "SELECT id FROM reviews WHERE associated_truck = ?"
            );
            statementDeleteRelated.setString(1, truckName);

            List<Integer> reviewIds = new ArrayList<>();
            try (ResultSet results = statementDeleteRelated.executeQuery()) {
                while (results.next()) {
                    reviewIds.add(results.getInt("id"));
                }
            }

            for (int reviewId : reviewIds) {
                deleteRatings(reviewId);
                deleteReplys(reviewId);
            }


            PreparedStatement statementDeleteReviews = connection.prepareStatement(
                    "DELETE FROM reviews WHERE associated_truck = ?"
            );
            statementDeleteReviews.setString(1, truckName);
            statementDeleteReviews.executeUpdate();
        }
    }

    private void storeReviews(String truckName, List<Review> reviews) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO reviews (author, associated_truck, text_review, outside_review, time_posted) VALUES (?, ?, ?, ?, ?)"
            );

            for (Review review : reviews) {
                statement.setString(1, review.getAuthorName());
                statement.setString(2, truckName);
                statement.setString(3, review.getText());
                statement.setBoolean(4, review.isImported());
                statement.setInt(5, (int) review.getTimePosted()
                        .atZone(ZoneId.systemDefault())
                        .toEpochSecond());
                statement.executeUpdate();

                ResultSet key = statement.getGeneratedKeys();
                if (key.next()) {
                    int reviewId = key.getInt(1);
                    storeRatings(reviewId, review.getRatings());

                    if (review.getReply() != null) {
                        storeReplys(reviewId, List.of(review.getReply()));
                    }
                }
            }
        }
    }

    /**
     * Saves the reviews for the truck, replacing the current reviews if they exist.
     *
     * @param truckName the truck's reviews to be saved
     * @param reviews the reviews of the truck
     * @throws SQLException if a database access error occurs
     */
    public void saveReviews(String truckName, List<Review> reviews) throws SQLException {
        deleteReviews(truckName);
        storeReviews(truckName, reviews);
    }

    /**
     * Fetches the menu ({@code List<MenuItem>}) from the database by the truck's name.
     *
     * @param truckName of the menu to load
     * @return the matching {@code List<MenuItem>}
     * @throws SQLException if a database access error occurs
     */
    public List<MenuItem> getMenu(String truckName) throws SQLException {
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

    private void deleteMenu(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM menu_items WHERE truck_name = ?"
            );
            statement.setString(1, truckName);
            statement.executeUpdate();
        }
    }

    private void storeMenu(String truckName, List<MenuItem> menu) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO menu_items (truck_name, name, description, price) VALUES (?, ?, ?, ?)"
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

    /**
     * Stores the menu of truckName, replacing the current menu if it exists.
     *
     * @param truckName the truck's menu to be saved.
     * @param menu the menu of said truck
     * @throws SQLException if a database access error occurs
     */
    public void saveMenu(String truckName, List<MenuItem> menu) throws SQLException {
        deleteMenu(truckName);
        storeMenu(truckName, menu);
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

    private void deleteCuisines(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM cuisines WHERE truck_name = ?"
            );
            statement.setString(1, truckName);
            statement.executeUpdate();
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

    private void saveCuisines(String truckName, List<String> cuisines) throws SQLException {
        deleteCuisines(truckName);
        storeCuisines(truckName, cuisines);
    }

    /**
     * Fetches the {@code FoodTruck} from the database by the truck's name.
     *
     * @param truckName of the menu to load
     * @return the matching {@code FoodTruck}
     * @throws SQLException if a database access error occurs
     */
    public FoodTruck getTruck(String truckName) throws SQLException {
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
            foodTruck.addItem(menuItem);
        }

        return foodTruck;
    }

    /**
     * Deletes the truck data.
     *
     * @param truck the truck to delete
     * @throws SQLException if a database access error occurs
     */
    public void deleteTruck(FoodTruck truck) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM food_trucks WHERE name = ?"
            );
            statement.setString(1, truck.getName());
            statement.executeUpdate();
        }

        deleteCuisines(truck.getName());
        deleteReviews(truck.getName());
        deleteMenu(truck.getName());
    }

    private void storeTruck(FoodTruck truck, User owner) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO food_trucks (name, owner, latitude, longitude) VALUES (?, ?, ?, ?)"
            );
            statement.setString(1, truck.getName());
            statement.setString(2, owner.getUserName());
            statement.setDouble(3, truck.getLocation().getLatitude());
            statement.setDouble(4, truck.getLocation().getLongitude());
            statement.executeUpdate();
        }


        saveMenu(truck.getName(), truck.getMenu());
        saveReviews(truck.getName(), truck.getReviews());
        saveCuisines(truck.getName(), truck.getCuisineType());
    }

    /**
     * Stores the truck in the database, replacing the current truck if it exists.
     *
     * @param truck the truck to be stored
     * @param owner the owner of the truck
     * @throws SQLException if a database access error occurs
     */
    public void saveTruck(FoodTruck truck, User owner) throws SQLException {
        deleteTruck(truck);
        storeTruck(truck, owner);
    }
}
