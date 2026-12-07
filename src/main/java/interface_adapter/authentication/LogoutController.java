package interface_adapter.authentication;

import use_case.logout.LogoutInputBoundary;

/** Sends logout requests to the logout use case. */
public class LogoutController {
    private final LogoutInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor logout use case
     */
    public LogoutController(LogoutInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Ends the current application session. */
    public void execute() {
        interactor.execute();
    }
}
