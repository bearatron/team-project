package use_case.logout;

import use_case.current_user.CurrentUserDataAccessInterface;

/** Clears the logged-in user from the application session. */
public class LogoutInteractor implements LogoutInputBoundary {
    private final CurrentUserDataAccessInterface currentUserDataAccess;
    private final LogoutOutputBoundary presenter;

    /**
     * Creates the logout use case.
     *
     * @param currentUserDataAccess application session storage
     * @param presenter output presenter
     */
    public LogoutInteractor(CurrentUserDataAccessInterface currentUserDataAccess,
                            LogoutOutputBoundary presenter) {
        this.currentUserDataAccess = currentUserDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        currentUserDataAccess.setCurrentUser(null);
        presenter.prepareSuccessView();
    }
}
