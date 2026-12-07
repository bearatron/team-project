package use_case.signup;

import entities.User;

/** Persists a new account and its default truck for owners. */
public interface SignUpDataAccessInterface {
    /**
     * Creates an account and, for an owner, a default truck in the same transaction.
     *
     * @param user account to create
     * @param password submitted password
     * @return {@code false} if the username is already taken
     */
    boolean createAccount(User user, String password);
}
