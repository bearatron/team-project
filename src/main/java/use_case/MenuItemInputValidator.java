package use_case;

import entities.MenuItem;
import entities.PriceRange;

import java.math.BigDecimal;

/**
 * Cleans and checks the menu item fields an owner types in, so that the Add
 * and Edit Menu Item use cases apply the same rules and error messages.
 */
public final class MenuItemInputValidator {

    private MenuItemInputValidator() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Returns the item name with surrounding spaces removed.
     *
     * @param name the name as typed by the user, possibly null
     * @return the trimmed name, or an empty string if name is null
     */
    public static String cleanName(String name) {
        if (name == null) {
            return "";
        }
        return name.trim();
    }

    /**
     * Returns the description with surrounding spaces removed.
     *
     * @param description the description as typed by the user, possibly null
     * @return the trimmed description, or an empty string if it is null
     */
    public static String cleanDescription(String description) {
        if (description == null) {
            return "";
        }
        return description.trim();
    }

    /**
     * Converts the price text to a number.
     *
     * @param priceText the price as typed by the user, possibly null
     * @return the price, or null if it is missing or not a number
     */
    public static BigDecimal parsePrice(String priceText) {
        if (priceText == null) {
            return null;
        }
        try {
            return new BigDecimal(priceText.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * Checks already-cleaned menu item fields against the menu item rules.
     *
     * @param name the cleaned name
     * @param price the parsed price, or null if the price was not a number
     * @param description the cleaned description
     * @return a message describing the first problem found, or null if the
     *     fields are valid
     */
    public static String findError(String name, BigDecimal price, String description) {
        String error = null;
        if (name.isEmpty()) {
            error = "Item name cannot be empty.";
        } else if (name.length() > MenuItem.MAX_NAME_LENGTH) {
            error = "Item name must be at most " + MenuItem.MAX_NAME_LENGTH + " characters.";
        } else if (price == null) {
            error = "Price must be a number.";
        } else if (price.signum() <= 0) {
            error = "Price must be greater than zero.";
        } else if (!PriceRange.hasValidDecimals(price)) {
            error = "Price can have at most " + PriceRange.MAX_DECIMAL_PLACES
                    + " decimal places.";
        } else if (description.length() > MenuItem.MAX_DESCRIPTION_LENGTH) {
            error = "Description must be at most "
                    + MenuItem.MAX_DESCRIPTION_LENGTH + " characters.";
        }
        return error;
    }
}
