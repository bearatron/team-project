package interface_adapter.top_bar;

import entities.UserType;

public class TopBarState {
    public static final String GUEST_VIEW = "guest";
    public static final String REVIEWER_VIEW = "reviewer";
    public static final String OWNER_VIEW = "owner";

    private String username;
    private UserType userType;

    public TopBarState() {
        setUser(null, null);
    }

    public TopBarState(String username, UserType userType) {
        setUser(username, userType);
    }

    public String getUsername() {
        return username;
    }

    public UserType getUserType() {
        return userType;
    }

    public void setUser(String username, UserType userType) {
        this.username = username;
        this.userType = userType;
    }

    public void resetUser() {
        setUser(null, null);
    }
}
