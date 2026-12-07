package use_case.signup;

import entities.User;

/** Persists a new account and its truck for owners. */
public interface SignUpDataAccessInterface {
    /**
     * Creates an account. An owner's truck is saved with the account in one transaction.
     *
     * @param user account to create
     * @param password submitted password
     * @param truck the required truck details for owners, or {@code null} for reviewers
     * @return the result of saving the new account
     */
    SignUpResult createAccount(User user, String password, OwnerTruckRegistration truck);
}
