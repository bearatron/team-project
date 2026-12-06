package interface_adapter.manage_menu;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * One menu item, ready to be shown as a row in the owner's menu list.
 *
 * @param name the item's name
 * @param description the item's description, which may be empty
 * @param price the item's price as text, for example "12.00"
 */
public record MenuItemRow(String name, String description, String price) {

    /** The number of decimal places shown in a price. */
    private static final int PRICE_DECIMAL_PLACES = 2;

    /**
     * Creates a row, writing the price with two decimal places.
     *
     * @param name the item's name
     * @param description the item's description, which may be empty
     * @param price the item's price
     * @return the row for that item
     */
    public static MenuItemRow of(String name, String description, BigDecimal price) {
        final String priceText =
                price.setScale(PRICE_DECIMAL_PLACES, RoundingMode.HALF_UP).toPlainString();
        return new MenuItemRow(name, description, priceText);
    }

    /**
     * Returns the text shown for this row in the menu list.
     *
     * @return the item's name and price, for example "Bibimbap  $12.00"
     */
    @Override
    public String toString() {
        return name + "  $" + price;
    }
}
