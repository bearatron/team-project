package data_access;

import entities.Location;
import entities.User;
import entities.UserType;
import use_case.signup.SignUpDataAccessInterface;
import use_case.signup.SignUpResult;

import java.sql.Connection;
import java.sql.SQLException;

/** Adapts the shared database to the signup use case. */
public class DatabaseSignUpDataAccessObject implements SignUpDataAccessInterface {
    private final DataBase database;

    /**
     * Creates the signup adapter.
     *
     * @param database shared account and truck storage
     */
    public DatabaseSignUpDataAccessObject(DataBase database) {
        this.database = database;
    }

    @Override
    public SignUpResult createAccount(User user, String password, String truckName) {
        if (user.getUserType() != UserType.OWNER) {
            return database.newUser(user, password) ? SignUpResult.CREATED : SignUpResult.USERNAME_TAKEN;
        }
        if (truckName == null || truckName.isBlank()) {
            throw new IllegalArgumentException("Owner signup requires a truck name.");
        }
        try (Connection connection = database.openTruckWriteConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!database.storeUser(connection, user, password)) {
                    connection.rollback();
                    return SignUpResult.USERNAME_TAKEN;
                }
                if (DataBase.getTruckOwner(connection, truckName) != null) {
                    connection.rollback();
                    return SignUpResult.TRUCK_NAME_TAKEN;
                }
                if (!DataBase.insertTruck(connection, truckName, user, Location.CAMPUS_CENTER)) {
                    throw new SQLException("The truck was not inserted.");
                }
                connection.commit();
                return SignUpResult.CREATED;
            } catch (SQLException error) {
                connection.rollback();
                throw error;
            }
        } catch (SQLException error) {
            throw new IllegalStateException("Could not save the owner and truck.", error);
        }
    }
}
