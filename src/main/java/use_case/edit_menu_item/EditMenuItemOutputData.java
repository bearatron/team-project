package use_case.edit_menu_item;

import java.math.BigDecimal;

/**
 * Output Data for the Edit Menu Item Use Case.
 */
public class EditMenuItemOutputData {

    private final String originalName;
    private final String newName;
    private final String description;
    private final BigDecimal price;

    /**
     * Creates the output data for a successful menu item edit.
     *
     * @param originalName the name the item had before the edit
     * @param newName the item's name after the edit
     * @param description the item's description after the edit
     * @param price the item's price after the edit
     */
    public EditMenuItemOutputData(String originalName, String newName,
                                  String description, BigDecimal price) {
        this.originalName = originalName;
        this.newName = newName;
        this.description = description;
        this.price = price;
    }

    /**
     * Returns the name the item had before the edit.
     *
     * @return the original name
     */
    public String getOriginalName() {
        return originalName;
    }

    /**
     * Returns the item's name after the edit.
     *
     * @return the new name
     */
    public String getNewName() {
        return newName;
    }

    /**
     * Returns the item's description after the edit.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the item's price after the edit.
     *
     * @return the price
     */
    public BigDecimal getPrice() {
        return price;
    }
}
