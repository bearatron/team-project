package use_case.edit_menu_item;

/**
 * The Input Data for the Edit Menu Item Use Case.
 */
public class EditMenuItemInputData {

    private final String username;
    private final String originalName;
    private final String newName;
    private final String price;
    private final String description;

    /**
     * Creates the input data for editing a menu item.
     *
     * @param username the username of the logged-in user
     * @param originalName the current name of the menu item being edited
     * @param newName the new name, which may be the same as the original name
     * @param price the new price as typed by the user
     * @param description the new description, which may be empty
     */
    public EditMenuItemInputData(String username, String originalName, String newName,
                                 String price, String description) {
        this.username = username;
        this.originalName = originalName;
        this.newName = newName;
        this.price = price;
        this.description = description;
    }

    String getUsername() {
        return username;
    }

    String getOriginalName() {
        return originalName;
    }

    String getNewName() {
        return newName;
    }

    String getPrice() {
        return price;
    }

    String getDescription() {
        return description;
    }
}
