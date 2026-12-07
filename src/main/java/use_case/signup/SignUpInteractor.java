package use_case.signup;

import entities.Location;
import entities.User;
import entities.UserType;
import use_case.current_user.CurrentUserDataAccessInterface;

/** Validates registration data and creates the requested account. */
public class SignUpInteractor implements SignUpInputBoundary {
    public static final int MIN_PASSWORD_LENGTH = 8;

    private final SignUpDataAccessInterface accountDataAccess;
    private final CurrentUserDataAccessInterface currentUserDataAccess;
    private final SignUpOutputBoundary presenter;

    /**
     * Creates the sign-up use case.
     *
     * @param accountDataAccess persistent account storage
     * @param currentUserDataAccess application session storage
     * @param presenter output presenter
     */
    public SignUpInteractor(SignUpDataAccessInterface accountDataAccess,
                            CurrentUserDataAccessInterface currentUserDataAccess,
                            SignUpOutputBoundary presenter) {
        this.accountDataAccess = accountDataAccess;
        this.currentUserDataAccess = currentUserDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SignUpInputData inputData) {
        final String username = clean(inputData.username());
        final String password = inputData.password();
        if (username.isEmpty()) {
            fail("Username cannot be empty.");
            return;
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            fail("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
            return;
        }
        if (!password.equals(inputData.repeatedPassword())) {
            fail("Passwords do not match.");
            return;
        }
        if (inputData.userType() == null) {
            fail("Choose an account type.");
            return;
        }

        final String truckName = inputData.truckName() == null ? "" : inputData.truckName().strip();
        if (inputData.userType() == UserType.OWNER && truckName.isEmpty()) {
            fail("Truck name cannot be empty.");
            return;
        }

        final User user = new User(username, inputData.userType());
        final OwnerTruckRegistration truck = user.getUserType() == UserType.OWNER
                ? new OwnerTruckRegistration(truckName, Location.CAMPUS_CENTER) : null;
        final SignUpResult result;
        try {
            result = accountDataAccess.createAccount(user, password, truck);
        } catch (RuntimeException exception) {
            fail("Could not save the account. Please try again.");
            return;
        }

        final String errorMessage = switch (result) {
            case USERNAME_TAKEN -> "That username is already taken.";
            case TRUCK_NAME_TAKEN -> "That truck name is already taken.";
            case CREATED -> null;
        };
        if (errorMessage != null) {
            fail(errorMessage);
            return;
        }
        currentUserDataAccess.setCurrentUser(user);
        presenter.prepareSuccessView(new SignUpOutputData(user));
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private void fail(String message) {
        presenter.prepareFailView(message);
    }
}
