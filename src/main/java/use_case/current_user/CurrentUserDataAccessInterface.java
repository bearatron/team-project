package use_case.current_user;

import entities.User;

/**
 * Data access interface for reading the user who is currently logged in.
 *
 * <p>Use cases that act on behalf of the logged-in user depend on this
 * interface to find out who that user is, instead of receiving a username
 * through their input data.</p>
 *
 * <p>The current user is session state held in memory and is not persisted.</p>
 */
public interface CurrentUserDataAccessInterface {

    /**
     * Returns the user who is currently logged in.
     *
     * @return the logged-in user, or {@code null} if no user is logged in
     */
    User getCurrentUser();

    /**
     * Sets the user who is currently logged in.
     *
     * @param user the user who logged in, or {@code null} to record that no
     *     user is logged in
     */
    void setCurrentUser(User user);
}

