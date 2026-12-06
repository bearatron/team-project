package interface_adapter.edit_menu_item;

import use_case.edit_menu_item.EditMenuItemInputBoundary;
import use_case.edit_menu_item.EditMenuItemInputData;

/**
 * The Controller for the Edit Menu Item Use Case.
 */
public class EditMenuItemController {

    private final EditMenuItemInputBoundary editMenuItemInteractor;

    /**
     * Creates a controller that sends requests to the given use case.
     *
     * @param editMenuItemInteractor the use case to call
     */
    public EditMenuItemController(EditMenuItemInputBoundary editMenuItemInteractor) {
        this.editMenuItemInteractor = editMenuItemInteractor;
    }

    /**
     * Executes the Edit Menu Item Use Case.
     *
     * @param username the username of the logged-in owner
     * @param originalName the current name of the menu item being edited
     * @param newName the new name typed by the owner
     * @param price the new price typed by the owner
     * @param description the new description typed by the owner
     */
    public void execute(String username, String originalName, String newName,
                        String price, String description) {
        final EditMenuItemInputData inputData = new EditMenuItemInputData(
                username, originalName, newName, price, description);
        editMenuItemInteractor.execute(inputData);
    }
}
