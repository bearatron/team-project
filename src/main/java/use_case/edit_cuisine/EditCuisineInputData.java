package use_case.edit_cuisine;

/**
 * The Input Data for the Edit Cuisine Use Case.
 */
public class EditCuisineInputData {

    private final String username;
    private final String cuisineText;

    /**
     * Creates the input data for editing a food truck's cuisines.
     *
     * @param username the username of the logged-in user
     * @param cuisineText the cuisines as typed by the user, separated by commas
     */
    public EditCuisineInputData(String username, String cuisineText) {
        this.username = username;
        this.cuisineText = cuisineText;
    }

    String getUsername() {
        return username;
    }

    String getCuisineText() {
        return cuisineText;
    }
}
