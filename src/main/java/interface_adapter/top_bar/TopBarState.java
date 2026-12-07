package interface_adapter.top_bar;

import entities.UserType;

/**
 * The state of the top bar, holding the currently logged-in user's username and type.
 * A {@code null} username and user type indicate that no user is logged in (guest).
 */
public class TopBarState {
    /** The view name for the top bar when no user is logged in. */
    public static final String GUEST_VIEW = "guest";

    /** The view name for the top bar when a reviewer is logged in. */
    public static final String REVIEWER_VIEW = "reviewer";

    /** The view name for the top bar when an owner is logged in. */
    public static final String OWNER_VIEW = "owner";

    private String username;
    private UserType userType;
    private OwnerTruckAction ownerTruckAction;

    /**
     * Creates a new TopBarState with no logged-in user.
     */
    public TopBarState() {
        setUser(null, null);
    }

    /**
     * Creates a new TopBarState for the given user.
     *
     * @param username the username of the logged-in user, or {@code null} if no user is logged in
     * @param userType the type of the logged-in user, or {@code null} if no user is logged in
     */
    public TopBarState(String username, UserType userType) {
        setUser(username, userType);
    }

    /**
     * Returns the username of the logged-in user.
     *
     * @return the username, or {@code null} if no user is logged in
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the type of the logged-in user.
     *
     * @return the user type, or {@code null} if no user is logged in
     */
    public UserType getUserType() {
        return userType;
    }

    /**
     * Sets the logged-in user.
     *
     * @param username the username of the logged-in user, or {@code null} if no user is logged in
     * @param userType the type of the logged-in user, or {@code null} if no user is logged in
     */
    public void setUser(String username, UserType userType) {
        this.username = username;
        this.userType = userType;
        ownerTruckAction = OwnerTruckAction.NONE;
    }

    /**
     * Returns the latest action for the owner.
     *
     * @return the action to show and run
     */
    public OwnerTruckAction getOwnerTruckAction() {
        return ownerTruckAction;
    }

    /**
     * Sets the action for the owner after an assignment check.
     *
     * @param ownerTruckAction the action to show and run
     */
    public void setOwnerTruckAction(OwnerTruckAction ownerTruckAction) {
        this.ownerTruckAction = ownerTruckAction;
    }

    /**
     * Clears the logged-in user, returning the state to the guest state.
     */
    public void resetUser() {
        setUser(null, null);
    }

    /**
     * Returns the name of the top bar view that matches the logged-in user's type.
     *
     * @return {@link #GUEST_VIEW} if no user is logged in, otherwise {@link #REVIEWER_VIEW}
     *     or {@link #OWNER_VIEW}
     */
    public String getViewName() {
        final String viewName;

        if (userType == null) {
            viewName = GUEST_VIEW;
        } else {
            switch (userType) {
                case REVIEWER -> viewName = REVIEWER_VIEW;
                case OWNER -> viewName = OWNER_VIEW;
                default -> viewName = GUEST_VIEW;
            }
        }
        return viewName;
    }
}
