package use_case.remove_menu_item;

/**
 * Input Boundary for the Remove Menu Item Use Case.
 */
public interface RemoveMenuItemInputBoundary {

    /**
     * Executes the remove menu item use case.
     *
     * @param removeMenuItemInputData the input data
     */
    void execute(RemoveMenuItemInputData removeMenuItemInputData);
}