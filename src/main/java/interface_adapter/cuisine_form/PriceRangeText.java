package interface_adapter.cuisine_form;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Turns a truck's lowest and highest menu prices into the price range text
 * shown in the cuisine form.
 */
public final class PriceRangeText {

    /** The text shown when the truck's menu is empty, so there is no price range. */
    public static final String NO_MENU_TEXT = "No menu items yet";

    /** The number of decimal places shown in a price. */
    private static final int PRICE_DECIMAL_PLACES = 2;

    private PriceRangeText() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Returns the price range as text, for example "$8.50 - $12.00".
     *
     * @param minPrice the lowest menu price, or null if the menu is empty
     * @param maxPrice the highest menu price, or null if the menu is empty
     * @return the price range text, or NO_MENU_TEXT if either price is null
     */
    public static String format(BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice == null || maxPrice == null) {
            return NO_MENU_TEXT;
        }
        return "$" + formatPrice(minPrice) + " - $" + formatPrice(maxPrice);
    }

    /**
     * Writes a price with two decimal places, the same way on every computer.
     *
     * @param price the price to write
     * @return the price as text, for example "8.50"
     */
    private static String formatPrice(BigDecimal price) {
        return price.setScale(PRICE_DECIMAL_PLACES, RoundingMode.HALF_UP).toPlainString();
    }
}
