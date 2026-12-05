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
     * Submits a reviewer or owner registration.
     *
     * @param username account name
     * @param password password
     * @param repeatedPassword repeated password
     * @param userType account type
     * @param truckName owner truck name
     * @param cuisines comma-separated cuisines
     * @param minimumPrice owner minimum price
     * @param maximumPrice owner maximum price
     * @param latitude owner truck latitude
     * @param longitude owner truck longitude
     */
    public void execute(String username, String password, String repeatedPassword,
                        UserType userType, String truckName, String cuisines,
                        String minimumPrice, String maximumPrice,
                        String latitude, String longitude) {
        interactor.execute(new SignUpInputData(username, password, repeatedPassword,
                userType, truckName, cuisines, minimumPrice, maximumPrice,
                latitude, longitude));
    }
}
