package use_case.login;

/** Runs the login use case. */
public interface LoginInputBoundary {
    /**
     * Attempts to log in with the supplied credentials.
     *
     * @param inputData submitted credentials
     */
    void execute(LoginInputData inputData);
}
