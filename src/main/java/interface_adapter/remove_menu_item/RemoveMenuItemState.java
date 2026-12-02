package interface_adapter.remove_menu_item;

/**
 * The state for the Remove Menu Item View Model.
 */
public class RemoveMenuItemState {
    private String name = "";
    private String errorMessage;
    private String successMessage;

    /**
     * Returns the name of the menu item the user has entered.
     *
     * @return the entered item name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the menu item the user has entered.
     *
     * @param name the entered item name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the error message to show, or null if there is no error.
     *
     * @return the error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message to show.
     *
     * @param errorMessage the error message, or null to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Returns the success message to show, or null if there is none.
     *
     * @return the success message
     */
    public String getSuccessMessage() {
        return successMessage;
    }

    /**
     * Sets the success message to show.
     *
     * @param successMessage the success message, or null to clear it
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }
}
