package use_case.signup;

import entities.UserType;

/** Submitted information for reviewer or owner registration. */
public record SignUpInputData(String username, String password, String repeatedPassword,
                              UserType userType, String truckName, String cuisines,
                              String minimumPrice, String maximumPrice,
                              String latitude, String longitude) {
}
