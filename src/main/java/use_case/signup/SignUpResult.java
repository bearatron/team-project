package use_case.signup;

/** Result of saving a signup request. */
public enum SignUpResult {
    CREATED,
    USERNAME_TAKEN,
    TRUCK_NAME_TAKEN
}
