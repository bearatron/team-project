package use_case.remove_menu_item;

/**
 * The Input Data for the Remove Menu Item Use Case.
 */
public class RemoveMenuItemInputData {

    private final String username;
    private final String name;

    /**
     * Creates the input data for removing a menu item.
     *
     * @param username the username of the logged-in user
     * @param name the name of the menu item to remove
     */
    public RemoveMenuItemInputData(String username, String name) {
        this.username = username;
        this.name = name;
    }

    String getUsername() {
        return username;
    }

    String getName() {
        return name;
    }
}
