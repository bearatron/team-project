package data_access;

import entities.User;
import use_case.signup.SignUpDataAccessInterface;

/** Adapts the shared database to the signup use case. */
public class DatabaseSignUpDataAccessObject implements SignUpDataAccessInterface {
    private final UserStorage userStorage;

    /**
     * Creates the signup adapter.
     *
     * @param userStorage shared user storage
     */
    public DatabaseSignUpDataAccessObject(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    @Override
    public boolean createAccount(User user, String password) {
        return userStorage.newUser(user, password);
    }
}
