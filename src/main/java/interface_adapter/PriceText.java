package interface_adapter;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Turns prices into the text shown in the truck list and on a truck's page.
 */
public final class PriceText {

    /** The number of decimal places shown in a price. */
    private static final int PRICE_DECIMAL_PLACES = 2;

    private PriceText() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Returns a price as text, for example "$8.50".
     *
     * @param price the price
     * @return the price text
     */
    public static String format(BigDecimal price) {
        return "$" + price.setScale(PRICE_DECIMAL_PLACES, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * Returns a price range as text, for example "$8.50 - $12.00", or a single price
     * if both ends are the same.
     *
     * @param minPrice the lowest price, or null if the menu is empty
     * @param maxPrice the highest price, or null if the menu is empty
     * @return the price range text, or an empty string if either price is null
     */
    public static String range(BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice == null || maxPrice == null) {
            return "";
        }
        if (minPrice.compareTo(maxPrice) == 0) {
            return format(minPrice);
        }
        return format(minPrice) + " - " + format(maxPrice);
    }
}
