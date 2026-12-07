package use_case.login;

import entities.User;

/** Reads stored accounts and checks their credentials. */
public interface LoginDataAccessInterface {
    /**
     * Finds an account by username.
     *
     * @param username the account name
     * @return the user, or {@code null} if none exists
     */
    User findUser(String username);

    /**
     * Checks a password without exposing the stored password hash.
     *
     * @param username the account name
     * @param password the submitted password
     * @return whether the password matches
     */
    boolean passwordMatches(String username, String password);
}
