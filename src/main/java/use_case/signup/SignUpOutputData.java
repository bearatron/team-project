package use_case.signup;

import entities.User;

/** Successful registration result. */
public record SignUpOutputData(User user, String truckName) {
}
