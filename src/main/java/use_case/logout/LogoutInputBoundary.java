package use_case.logout;

/** Runs the logout use case. */
public interface LogoutInputBoundary {
    /** Clears the current application session. */
    void execute();
}
