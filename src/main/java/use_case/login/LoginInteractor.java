package use_case.login;

import entities.User;
import use_case.current_user.CurrentUserDataAccessInterface;

/** Implements credential checking and session creation. */
public class LoginInteractor implements LoginInputBoundary {
    private static final String INVALID_CREDENTIALS = "Invalid username or password.";

    private final LoginDataAccessInterface accountDataAccess;
    private final CurrentUserDataAccessInterface currentUserDataAccess;
    private final LoginOutputBoundary presenter;

    /**
     * Creates the login use case.
     *
     * @param accountDataAccess persistent account lookup
     * @param currentUserDataAccess application session storage
     * @param presenter output presenter
     */
    public LoginInteractor(LoginDataAccessInterface accountDataAccess,
                           CurrentUserDataAccessInterface currentUserDataAccess,
                           LoginOutputBoundary presenter) {
        this.accountDataAccess = accountDataAccess;
        this.currentUserDataAccess = currentUserDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(LoginInputData inputData) {
        final String username = inputData.username() == null
                ? "" : inputData.username().trim();
        final String password = inputData.password();
        if (username.isEmpty() || password == null || password.isEmpty()
                || !accountDataAccess.passwordMatches(username, password)) {
            presenter.prepareFailView(INVALID_CREDENTIALS);
            return;
        }

        final User user = accountDataAccess.findUser(username);
        if (user == null) {
            presenter.prepareFailView(INVALID_CREDENTIALS);
            return;
        }

        currentUserDataAccess.setCurrentUser(user);
        presenter.prepareSuccessView(new LoginOutputData(user));
    }
}
