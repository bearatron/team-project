package data_access;

import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
     * Fetches a {@code FoodTruck} from the database by the truck's name.
     *
     * @param truckName of the user to load
     * @return the matching {@code FoodTruck}, or {@code null} if no food truck is found
     * @throws SQLException if a database access error occurs
     */
    public FoodTruck getFoodTruck(String truckName) throws SQLException {
        try (Connection connection = DriverManager.getConnection(this.databaseUrl());) {
            PreparedStatement getLocationStatement = connection.prepareStatement(
                    "SELECT latitude, longitude FROM food_trucks WHERE name = ?"
            );
            getLocationStatement.setString(1, truckName);
            ResultSet locationResults = getLocationStatement.executeQuery();

            // Truck doesn't exist
            if (!locationResults.next()) {
                return null;
            }

            double latitude = locationResults.getDouble("latitude");
            double longitude = locationResults.getDouble("longitude");
            Location location = new Location(latitude, longitude);

            return null;
        }
    }
}
