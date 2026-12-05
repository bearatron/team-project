package interface_adapter.view_owner_cuisine;

import use_case.view_owner_cuisine.ViewOwnerCuisineInputBoundary;
import use_case.view_owner_cuisine.ViewOwnerCuisineInputData;

/**
 * The Controller for the View Owner Cuisine Use Case.
 */
public class ViewOwnerCuisineController {

    private final ViewOwnerCuisineInputBoundary viewOwnerCuisineInteractor;

    /**
     * Creates a controller that sends requests to the given use case.
     *
     * @param viewOwnerCuisineInteractor the use case to call
     */
    public ViewOwnerCuisineController(ViewOwnerCuisineInputBoundary viewOwnerCuisineInteractor) {
        this.viewOwnerCuisineInteractor = viewOwnerCuisineInteractor;
    }

    /**
     * Executes the View Owner Cuisine Use Case, which fills the cuisine form
     * with the owner's current cuisines and price range.
     *
     * @param username the username of the logged-in owner
     */
    public void execute(String username) {
        final ViewOwnerCuisineInputData inputData = new ViewOwnerCuisineInputData(username);
        viewOwnerCuisineInteractor.execute(inputData);
    }
}
