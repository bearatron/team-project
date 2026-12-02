package use_case.remove_menu_item;

/**
 * Output Data for the Remove Menu Item Use Case.
 */
public class RemoveMenuItemOutputData {

    private final String name;

    /**
     * Creates the output data for a successful menu item removal.
     *
     * @param name the name of the menu item that was removed
     */
    public RemoveMenuItemOutputData(String name) {
        this.name = name;
    }

    /**
     * Returns the name of the menu item that was removed.
     *
     * @return the removed item's name
     */
    public String getName() {
        return name;
    }
}
