package use_case.signup;

import entities.User;

/** Persists an account and, for an owner, its initial truck registration. */
public interface SignUpDataAccessInterface {
    /**
     * Creates an account.
     *
     * @param user account to create
     * @param password submitted password
     * @return {@code false} if the username is already taken
     */
    boolean createAccount(User user, String password);
}
