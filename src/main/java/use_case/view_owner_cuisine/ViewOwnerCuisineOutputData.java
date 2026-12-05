package use_case.view_owner_cuisine;

import java.math.BigDecimal;
import java.util.List;

/**
 * Output Data for the View Owner Cuisine Use Case: the owner's current
 * cuisines and the price range calculated from their menu.
 */
public class ViewOwnerCuisineOutputData {

    private final List<String> cuisines;
    private final BigDecimal minPrice;
    private final BigDecimal maxPrice;

    /**
     * Creates the output data holding the truck's current details. Copies the
     * cuisines so that later changes to the given list do not affect it.
     *
     * @param cuisines the truck's current cuisines
     * @param minPrice the cheapest menu price, or null if the menu is empty
     * @param maxPrice the most expensive menu price, or null if the menu is empty
     */
    public ViewOwnerCuisineOutputData(List<String> cuisines, BigDecimal minPrice,
                                      BigDecimal maxPrice) {
        this.cuisines = List.copyOf(cuisines);
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    /**
     * Returns the truck's current cuisines.
     *
     * @return an unmodifiable list of cuisines
     */
    public List<String> getCuisines() {
        return cuisines;
    }

    /**
     * Returns the cheapest price on the truck's menu.
     *
     * @return the minimum price, or null if the menu is empty
     */
    public BigDecimal getMinPrice() {
        return minPrice;
    }

    /**
     * Returns the most expensive price on the truck's menu.
     *
     * @return the maximum price, or null if the menu is empty
     */
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }
}
