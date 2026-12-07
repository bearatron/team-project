package data_access;

import entities.Location;
import entities.User;
import use_case.create_truck.CreateTruckDataAccessInterface;
import use_case.create_truck.CreateTruckResult;

import java.sql.Connection;
import java.sql.SQLException;

/** Adds a truck using the shared database's existing queries and insert. */
public class DatabaseCreateTruckDataAccessObject implements CreateTruckDataAccessInterface {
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
        try (Connection connection = database.openTruckWriteConnection()) {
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
        if (DataBase.getTruckOwner(connection, name) != null) {
            return CreateTruckResult.NAME_TAKEN;
        }
        if (!DataBase.insertTruck(connection, name, owner, location)) {
            throw new SQLException("The truck was not inserted.");
        }
        return CreateTruckResult.CREATED;
    }
}
