package interface_adapter.edit_cuisine;

import use_case.edit_cuisine.EditCuisineInputBoundary;
import use_case.edit_cuisine.EditCuisineInputData;

/**
 * The Controller for the Edit Cuisine Use Case.
 */
public class EditCuisineController {

    private final EditCuisineInputBoundary editCuisineInteractor;

    /**
     * Creates a controller that sends requests to the given use case.
     *
     * @param editCuisineInteractor the use case to call
     */
    public EditCuisineController(EditCuisineInputBoundary editCuisineInteractor) {
        this.editCuisineInteractor = editCuisineInteractor;
    }

    /**
     * Executes the Edit Cuisine Use Case.
     *
     * @param username the username of the logged-in owner
     * @param cuisineText the cuisines as typed in the form, separated by commas
     */
    public void execute(String username, String cuisineText) {
        final EditCuisineInputData inputData = new EditCuisineInputData(username, cuisineText);
        editCuisineInteractor.execute(inputData);
    }
}
