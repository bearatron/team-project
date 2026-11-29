package data_access;

import entities.Category;
import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import entities.Reply;
import entities.Review;
import entities.User;
import entities.UserType;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SQLite database wrapper where all persisting data is stored.
 */
public class DataBase {

    private final String path;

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

    private List<Review> getTruckReviews(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT id, author, text_review, outside_review, time_posted FROM reviews WHERE associated_truck = ?"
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
                        getUser(author),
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
}
