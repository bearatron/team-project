package use_case.logout;

/** Presents a completed logout. */
public interface LogoutOutputBoundary {
    /** Notifies the presenter that the session has ended. */
    void prepareSuccessView();
}
