package use_case.signup;

import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;
import use_case.current_user.CurrentUserDataAccessInterface;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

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

        final User user = new User(username, inputData.userType());
        final Registration registration = createRegistration(inputData);
        if (!registration.valid()) {
            fail(registration.error());
            return;
        }

        try {
            final boolean created = accountDataAccess.createAccount(user, password,
                    registration.truck(), registration.minimumPrice(),
                    registration.maximumPrice());
            if (!created) {
                fail("That username is already taken.");
                return;
            }
        } catch (RuntimeException exception) {
            fail("Could not save the account. Please try again.");
            return;
        }

        currentUserDataAccess.setCurrentUser(user);
        presenter.prepareSuccessView(new SignUpOutputData(user, registration.truckName()));
    }

    private Registration createRegistration(SignUpInputData inputData) {
        if (inputData.userType() == UserType.REVIEWER) {
            return Registration.reviewer();
        }

        final String truckName = clean(inputData.truckName());
        if (truckName.isEmpty()) {
            return Registration.invalid("Food truck name cannot be empty.");
        }
        final List<String> cuisines = inputData.cuisines() == null ? List.of()
                : Arrays.stream(inputData.cuisines().split(","))
                        .map(String::trim).filter(value -> !value.isEmpty()).toList();
        if (cuisines.isEmpty()) {
            return Registration.invalid("Enter at least one cuisine.");
        }

        final BigDecimal minimum = parsePrice(inputData.minimumPrice());
        final BigDecimal maximum = parsePrice(inputData.maximumPrice());
        if (minimum == null || maximum == null || minimum.signum() < 0
                || maximum.compareTo(minimum) < 0) {
            return Registration.invalid("Enter a valid price range with minimum no greater than maximum.");
        }

        try {
            final double latitude = Double.parseDouble(clean(inputData.latitude()));
            final double longitude = Double.parseDouble(clean(inputData.longitude()));
            final FoodTruck truck = new FoodTruck(truckName,
                    new Location(latitude, longitude), cuisines, List.of());
            return Registration.owner(truck, minimum, maximum);
        } catch (IllegalArgumentException exception) {
            return Registration.invalid("Enter valid latitude and longitude coordinates.");
        }
    }

    private static BigDecimal parsePrice(String value) {
        try {
            return new BigDecimal(clean(value));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private void fail(String message) {
        presenter.prepareFailView(message);
    }

    private record Registration(boolean valid, FoodTruck truck, String truckName,
                                BigDecimal minimumPrice, BigDecimal maximumPrice,
                                String error) {
        private static Registration reviewer() {
            return new Registration(true, null, null, null, null, null);
        }

        private static Registration owner(FoodTruck truck, BigDecimal minimum,
                                          BigDecimal maximum) {
            return new Registration(true, truck, truck.getName(), minimum, maximum, null);
        }

        private static Registration invalid(String error) {
            return new Registration(false, null, null, null, null, error);
        }
    }
}
