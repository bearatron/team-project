package data_access;

import entities.User;
import use_case.signup.SignUpDataAccessInterface;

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
    public boolean createAccount(User user, String password, String truckName) {
        return database.createAccount(user, password, truckName);
    }
}
