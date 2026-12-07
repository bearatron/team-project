package data_access;

import entities.User;
import use_case.login.LoginDataAccessInterface;

/** Adapts the shared user store to the login use case. */
public class DatabaseLoginDataAccessObject implements LoginDataAccessInterface {
    private final UserStorage userStorage;

    /**
     * Creates a login data access object backed by the application user store.
     *
     * @param userStorage persistent user storage
     */
    public DatabaseLoginDataAccessObject(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    @Override
    public User findUser(String username) {
        return userStorage.loadUser(username);
    }

    @Override
    public boolean passwordMatches(String username, String password) {
        return userStorage.checkPassword(username, password);
    }
}
