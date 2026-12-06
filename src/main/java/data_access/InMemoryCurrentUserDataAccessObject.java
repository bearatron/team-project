package data_access;

import entities.User;
import use_case.current_user.CurrentUserDataAccessInterface;

/**
 * In-memory storage for the user who is currently logged in.
 *
 * <p>The current user is kept only while the program
 * runs, so every launch starts with no one logged in.</p>
 *
 * <p>Only one instance should be created in the app builder and shared
 * with every use case that needs the current user.</p>
 */
public class InMemoryCurrentUserDataAccessObject implements CurrentUserDataAccessInterface {
    private User currentUser;

    /**
     * Creates a store with no user logged in.
     */
    public InMemoryCurrentUserDataAccessObject() {
        this.currentUser = null;
    }

    @Override
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    @Override
    public User getCurrentUser() {
        return currentUser;
    }
}
