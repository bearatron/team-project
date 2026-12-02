package interface_adapter.remove_menu_item;

import use_case.remove_menu_item.RemoveMenuItemInputBoundary;
import use_case.remove_menu_item.RemoveMenuItemInputData;

/**
 * The Controller for the Remove Menu Item Use Case.
 */
public class RemoveMenuItemController {

    private final RemoveMenuItemInputBoundary removeMenuItemInteractor;

    /**
     * Creates a controller that sends requests to the given use case.
     *
     * @param removeMenuItemInteractor the use case to call
     */
    public RemoveMenuItemController(RemoveMenuItemInputBoundary removeMenuItemInteractor) {
        this.removeMenuItemInteractor = removeMenuItemInteractor;
    }

    /**
     * Executes the Remove Menu Item Use Case.
     *
     * @param username the username of the logged-in owner
     * @param name the name of the menu item to remove
     */
    public void execute(String username, String name) {
        final RemoveMenuItemInputData inputData = new RemoveMenuItemInputData(username, name);
        removeMenuItemInteractor.execute(inputData);
    }
}
