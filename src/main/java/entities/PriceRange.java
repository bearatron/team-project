package entities;

import org.apache.commons.lang3.Validate;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * The range of prices a food truck charges, from its cheapest to its most
 * expensive menu item. Food trucks calculate it from their menu.
 */
public class PriceRange {
    /** The most decimal places a price may have (prices are stored in cents). */
    public static final int MAX_DECIMAL_PLACES = 2;

    private final BigDecimal min;
    private final BigDecimal max;

    /**
     * Creates a price range from min to max.
     *
     * @param min the lowest price; must not be negative
     * @param max the highest price; must not be less than min
     * @throws NullPointerException if min or max is null
     * @throws IllegalArgumentException if either price is negative, has more
     *     than two decimal places, or min is greater than max
     */
    public PriceRange(BigDecimal min, BigDecimal max) {
        Validate.notNull(min, "Minimum price cannot be null");
        Validate.notNull(max, "Maximum price cannot be null");
        Validate.isTrue(min.signum() >= 0, "Minimum price cannot be negative");
        Validate.isTrue(hasValidDecimals(min) && hasValidDecimals(max),
                "Prices must have at most %d decimal places", MAX_DECIMAL_PLACES);
        Validate.isTrue(min.compareTo(max) <= 0,
                "Minimum price cannot be greater than maximum price");

        this.min = min;
        this.max = max;
    }

    /**
     * Returns whether the given price has at most two decimal places.
     *
     * @param price the price to check
     * @return true if the price has at most two decimal places
     */
    public static boolean hasValidDecimals(BigDecimal price) {
        return price.stripTrailingZeros().scale() <= MAX_DECIMAL_PLACES;
    }

    /**
     * Returns the lowest price in this range.
     *
     * @return the minimum price
     */
    public BigDecimal getMin() {
        return min;
    }

    /**
     * Returns the highest price in this range.
     *
     * @return the maximum price
     */
    public BigDecimal getMax() {
        return max;
    }

    /**
     * Two price ranges are equal when their prices have the same values,
     * so 8.5 and 8.50 count as the same price.
     *
     * @param other the object to compare with
     * @return true if other is a PriceRange with the same min and max values
     */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof PriceRange)) {
            return false;
        }
        final PriceRange range = (PriceRange) other;
        return min.compareTo(range.min) == 0 && max.compareTo(range.max) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(min.stripTrailingZeros(), max.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return String.format("$%.2f - $%.2f", min, max);
    }
}