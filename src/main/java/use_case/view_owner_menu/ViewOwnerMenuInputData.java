package use_case.view_owner_menu;

/**
 * The Input Data for the View Owner Menu Use Case.
 */
public class ViewOwnerMenuInputData {

    private final String username;

    /**
     * Creates the input data for viewing the logged-in owner's menu.
     *
     * @param username the username of the logged-in user
     */
    public ViewOwnerMenuInputData(String username) {
        this.username = username;
    }

    String getUsername() {
        return username;
    }
}
