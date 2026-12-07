package use_case.view_owner_location;

/**
 * The Input Data for the View Owner Location Use Case.
 */
public class ViewOwnerLocationInputData {

    private final String username;

    /**
     * Creates the input data for viewing the logged-in owner's truck location.
     *
     * @param username the username of the logged-in user
     */
    public ViewOwnerLocationInputData(String username) {
        this.username = username;
    }

    String getUsername() {
        return username;
    }
}
