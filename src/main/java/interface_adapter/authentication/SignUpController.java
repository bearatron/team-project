package interface_adapter.authentication;

import entities.UserType;
import use_case.signup.SignUpInputBoundary;
import use_case.signup.SignUpInputData;

/** Sends registration form submissions to the sign-up use case. */
public class SignUpController {
    private final SignUpInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor sign-up use case
     */
    public SignUpController(SignUpInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Submits an account registration.
     *
     * @param username account name
     * @param password password
     * @param repeatedPassword repeated password
     * @param userType account type
     * @param truckName optional name for an owner's truck
     */
    public void execute(String username, String password, String repeatedPassword,
                        UserType userType, String truckName) {
        interactor.execute(new SignUpInputData(username, password, repeatedPassword, userType, truckName));
    }
}
