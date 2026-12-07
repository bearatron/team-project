package interface_adapter.view_owner_location;

import use_case.view_owner_location.ViewOwnerLocationInputBoundary;
import use_case.view_owner_location.ViewOwnerLocationInputData;

/**
 * The Controller for the View Owner Location Use Case.
 */
public class ViewOwnerLocationController {

    private final ViewOwnerLocationInputBoundary viewOwnerLocationInteractor;

    /**
     * Creates a controller that sends requests to the given use case.
     *
     * @param viewOwnerLocationInteractor the use case to call
     */
    public ViewOwnerLocationController(ViewOwnerLocationInputBoundary viewOwnerLocationInteractor) {
        this.viewOwnerLocationInteractor = viewOwnerLocationInteractor;
    }

    /**
     * Executes the View Owner Location Use Case, which selects the owner's
     * truck on the map and lets them start moving it.
     *
     * @param username the username of the logged-in owner
     */
    public void execute(String username) {
        viewOwnerLocationInteractor.execute(new ViewOwnerLocationInputData(username));
    }
}
