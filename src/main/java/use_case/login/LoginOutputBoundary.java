package use_case.login;

/** Presents the result of a login attempt. */
public interface LoginOutputBoundary {
    /**
     * Presents a successful login.
     *
     * @param outputData the authenticated user
     */
    void prepareSuccessView(LoginOutputData outputData);

    /**
     * Presents a failed login.
     *
     * @param errorMessage a non-sensitive error message
     */
    void prepareFailView(String errorMessage);
}
