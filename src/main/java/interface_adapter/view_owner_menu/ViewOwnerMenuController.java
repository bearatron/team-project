package interface_adapter.view_owner_menu;

import use_case.view_owner_menu.ViewOwnerMenuInputBoundary;
import use_case.view_owner_menu.ViewOwnerMenuInputData;

/**
 * The Controller for the View Owner Menu Use Case.
 */
public class ViewOwnerMenuController {

    private final ViewOwnerMenuInputBoundary viewOwnerMenuInteractor;

    /**
     * Creates a controller that sends requests to the given use case.
     *
     * @param viewOwnerMenuInteractor the use case to call
     */
    public ViewOwnerMenuController(ViewOwnerMenuInputBoundary viewOwnerMenuInteractor) {
        this.viewOwnerMenuInteractor = viewOwnerMenuInteractor;
    }

    /**
     * Executes the View Owner Menu Use Case.
     *
     * @param username the username of the logged-in owner
     */
    public void execute(String username) {
        final ViewOwnerMenuInputData inputData = new ViewOwnerMenuInputData(username);
        viewOwnerMenuInteractor.execute(inputData);
    }
}
