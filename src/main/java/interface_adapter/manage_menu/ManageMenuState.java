package interface_adapter.manage_menu;

import java.util.ArrayList;
import java.util.List;

/**
 * The state for the Manage Menu View Model: the owner's menu list, the item
 * selected for editing, the edit form's fields, and any message to show.
 */
public class ManageMenuState {
    private List<MenuItemRow> items = new ArrayList<>();
    private String selectedName;
    private String name = "";
    private String price = "";
    private String description = "";
    private String errorMessage;
    private String successMessage;

    /**
     * Returns the rows of the owner's menu, in menu order.
     *
     * @return an unmodifiable list of rows
     */
    public List<MenuItemRow> getItems() {
        return List.copyOf(items);
    }

    /**
     * Replaces the rows of the owner's menu.
     *
     * @param items the rows, in menu order
     */
    public void setItems(List<MenuItemRow> items) {
        this.items = new ArrayList<>(items);
    }

    /**
     * Replaces the row with the given name. Names are compared
     * case-insensitively, the same way the food truck compares menu item names.
     *
     * @param oldName the name of the row to replace
     * @param newRow the row to put in its place
     */
    public void replaceItem(String oldName, MenuItemRow newRow) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).name().equalsIgnoreCase(oldName)) {
                items.set(i, newRow);
                return;
            }
        }
    }

    /**
     * Removes the row with the given name from the list. Names are compared
     * case-insensitively, the same way the food truck compares menu item names.
     * Does nothing if no row has that name.
     *
     * @param name the name of the row to remove
     */
    public void removeItem(String name) {
        items.removeIf(row -> row.name().equalsIgnoreCase(name));
    }

    /**
     * Selects the given row for editing: remembers its name and fills the
     * edit form with its current values. Clears any message from before.
     *
     * @param row the row the owner selected
     */
    public void selectItem(MenuItemRow row) {
        selectedName = row.name();
        name = row.name();
        price = row.price();
        description = row.description();
        errorMessage = null;
        successMessage = null;
    }

    /**
     * Returns the name of the item being edited, or null if none is selected.
     *
     * @return the selected item's name
     */
    public String getSelectedName() {
        return selectedName;
    }

    /**
     * Sets the name of the item being edited.
     *
     * @param selectedName the selected item's name, or null for no selection
     */
    public void setSelectedName(String selectedName) {
        this.selectedName = selectedName;
    }

    /**
     * Returns the name typed in the edit form.
     *
     * @return the name field's text
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name shown in the edit form.
     *
     * @param name the name field's text
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the price typed in the edit form.
     *
     * @return the price field's text
     */
    public String getPrice() {
        return price;
    }

    /**
     * Sets the price shown in the edit form.
     *
     * @param price the price field's text
     */
    public void setPrice(String price) {
        this.price = price;
    }

    /**
     * Returns the description typed in the edit form.
     *
     * @return the description field's text
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description shown in the edit form.
     *
     * @param description the description field's text
     */
    public void setDescription(String description) {
        this.description = description;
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
