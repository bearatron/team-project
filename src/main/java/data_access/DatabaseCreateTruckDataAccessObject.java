package data_access;

import entities.Location;
import entities.User;
import org.sqlite.SQLiteConfig;
import use_case.create_truck.CreateTruckDataAccessInterface;
import use_case.create_truck.CreateTruckResult;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Adds a truck using the shared database's existing queries and insert. */
public class DatabaseCreateTruckDataAccessObject implements CreateTruckDataAccessInterface {
    private static final String DEFAULT_NAME_PREFIX = "Food Truck ";

    private final DataBase database;

    /**
     * Creates the adapter for truck assignment.
     *
     * @param database shared application database
     */
    public DatabaseCreateTruckDataAccessObject(DataBase database) {
        this.database = database;
    }

    @Override
    public CreateTruckResult createTruck(User owner, String name, Location location) {
        final SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        // Reserve the write lock before checking names or ownership, even across app instances.
        config.setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE);
        try (Connection connection = DriverManager.getConnection(database.databaseUrl(), config.toProperties())) {
            connection.setAutoCommit(false);
            try {
                final CreateTruckResult result = assignTruck(connection, owner, name, location);
                connection.commit();
                return result;
            } catch (SQLException error) {
                connection.rollback();
                return CreateTruckResult.SAVE_FAILED;
            }
        } catch (SQLException error) {
            return CreateTruckResult.SAVE_FAILED;
        }
    }

    private static CreateTruckResult assignTruck(Connection connection, User owner, String name, Location location)
            throws SQLException {
        if (DataBase.getTruckNameByOwner(connection, owner) != null) {
            return CreateTruckResult.ALREADY_ASSIGNED;
        }
        final String truckName;
        if (name.isEmpty()) {
            truckName = nextTruckName(connection);
        } else if (DataBase.getTruckOwner(connection, name) != null) {
            return CreateTruckResult.NAME_TAKEN;
        } else {
            truckName = name;
        }
        if (!DataBase.insertTruck(connection, truckName, owner, location)) {
            throw new SQLException("The truck was not inserted.");
        }
        return CreateTruckResult.CREATED;
    }

    private static String nextTruckName(Connection connection) throws SQLException {
        int number = 1;
        while (DataBase.getTruckOwner(connection, DEFAULT_NAME_PREFIX + number) != null) {
            number++;
        }
        return DEFAULT_NAME_PREFIX + number;
    }
}
