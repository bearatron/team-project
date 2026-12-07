package use_case.signup;

/** Presents the result of an account registration attempt. */
public interface SignUpOutputBoundary {
    /**
     * Presents successful registration.
     *
     * @param outputData registered account details
     */
    void prepareSuccessView(SignUpOutputData outputData);

    /**
     * Presents a registration error.
     *
     * @param errorMessage validation or storage error
     */
    void prepareFailView(String errorMessage);
}
