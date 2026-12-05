package data_access;

import entities.User;

/**
 * Storage to create and load users.
 */
public interface UserStorage {
    /**
     * Adds a new user to the storage.
     *
     * @param user the user to add
     * @param password the user's password
     * @return weather or not was added (not added if user already exists)
     */
    boolean newUser(User user, String password);

    /**
     * Loads the user from the given username.
     *
     * @param username the user to load
     * @return the user or {@code null} if the user doesn't exist
     */
    User loadUser(String username);

    /**
     * Checks whether the given password is correct for the given user.
     * The username is matched case-insensitively.
     *
     * @param username the user to check
     * @param password the password to check
     * @return true if the user exists and the password matches, false otherwise
     */
    boolean checkPassword(String username, String password);
}
