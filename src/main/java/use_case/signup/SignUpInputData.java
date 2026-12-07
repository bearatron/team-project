package use_case.signup;

import entities.UserType;

/** Submitted account information. */
public record SignUpInputData(String username, String password, String repeatedPassword,
                              UserType userType, String truckName) {
}
