package use_case.list_trucks;

import java.math.BigDecimal;
import java.util.List;

/**
 * A short summary of a food truck, for one entry in the truck list.
 *
 * @param name the truck's name (unique, case-insensitive)
 * @param cuisines the truck's cuisines, in the order the owner entered them
 * @param minPrice the cheapest menu price, or {@code null} if the menu is empty
 * @param maxPrice the most expensive menu price, or {@code null} if the menu is empty
 * @param overallAverage the average overall rating, or {@code null} if there are no reviews
 * @param reviewCount the number of reviews the overall average is based on
 */
public record TruckSummary(String name, List<String> cuisines, BigDecimal minPrice,
                           BigDecimal maxPrice, Double overallAverage, int reviewCount) {

    /**
     * Copies the cuisines so later changes to the given list do not leak in.
     */
    public TruckSummary {
        cuisines = List.copyOf(cuisines);
    }
}
