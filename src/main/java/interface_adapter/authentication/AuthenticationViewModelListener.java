package interface_adapter.authentication;

/** A view that reacts to session or authentication message changes. */
public interface AuthenticationViewModelListener {
    /** Called after authentication state changes. */
    void authenticationChanged();
}
