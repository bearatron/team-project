package interface_adapter.authentication;

import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

/** Sends login form submissions to the login use case. */
public class LoginController {
    private final LoginInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor login use case
     */
    public LoginController(LoginInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Attempts login with the supplied credentials.
     *
     * @param username account name
     * @param password password
     */
    public void execute(String username, String password) {
        interactor.execute(new LoginInputData(username, password));
    }
}
