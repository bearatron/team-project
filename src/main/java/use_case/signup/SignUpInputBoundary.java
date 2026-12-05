package use_case.signup;

/** Runs the account registration use case. */
public interface SignUpInputBoundary {
    /**
     * Validates and creates an account.
     *
     * @param inputData submitted registration fields
     */
    void execute(SignUpInputData inputData);
}
