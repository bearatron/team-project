package interface_adapter.authentication;

import entities.User;

import java.util.ArrayList;
import java.util.List;

/** Shares the current session and authentication message with Swing views. */
public class AuthenticationViewModel {
    private final List<AuthenticationViewModelListener> listeners = new ArrayList<>();
    private User currentUser;
    private String message;
    private boolean error;

    /**
     * Returns the signed-in user.
     *
     * @return current user, or {@code null} for a guest session
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Returns the latest authentication message.
     *
     * @return message to display, or {@code null}
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns whether the message represents an error.
     *
     * @return {@code true} for errors
     */
    public boolean isError() {
        return error;
    }

    /** Clears a previous form error while keeping the current user and confirmations. */
    public void clearErrorMessage() {
        if (error) {
            setState(currentUser, null, false);
        }
    }

    /**
     * Registers a view listener.
     *
     * @param listener listener to notify
     */
    public void addListener(AuthenticationViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Replaces the current session and its message.
     *
     * @param user signed-in user, or {@code null}
     * @param newMessage message to show
     * @param isError whether the message is an error
     */
    public void setState(User user, String newMessage, boolean isError) {
        currentUser = user;
        message = newMessage;
        error = isError;
        for (AuthenticationViewModelListener listener : listeners) {
            listener.authenticationChanged();
        }
    }
}
