package use_case.view_owner_cuisine;

/**
 * The Input Data for the View Owner Cuisine Use Case.
 */
public class ViewOwnerCuisineInputData {

    private final String username;

    /**
     * Creates the input data for viewing the logged-in owner's cuisines and
     * price range.
     *
     * @param username the username of the logged-in user
     */
    public ViewOwnerCuisineInputData(String username) {
        this.username = username;
    }

    String getUsername() {
        return username;
    }
}

