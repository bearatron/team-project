package use_case.view_truck_details;

import use_case.CategoryRating;

import java.math.BigDecimal;
import java.util.List;

/**
 * Output Data for the View Truck Details Use Case.
 */
public class ViewTruckDetailsOutputData {

    private final String name;
    private final List<String> cuisines;
    private final BigDecimal minPrice;
    private final BigDecimal maxPrice;
    private final List<TruckMenuItem> menu;
    private final CategoryRating overallRating;
    private final List<CategoryRating> ratings;

    /**
     * Creates the output data. Copies the lists so later changes to them do not leak in.
     *
     * @param name the truck's name
     * @param cuisines the truck's cuisines
     * @param minPrice the cheapest menu price, or null if the menu is empty
     * @param maxPrice the most expensive menu price, or null if the menu is empty
     * @param menu the truck's menu, in menu order
     * @param overallRating the average overall rating
     * @param ratings the average rating in each category, in the order of the categories
     */
    public ViewTruckDetailsOutputData(String name, List<String> cuisines, BigDecimal minPrice,
                                      BigDecimal maxPrice, List<TruckMenuItem> menu,
                                      CategoryRating overallRating, List<CategoryRating> ratings) {
        this.name = name;
        this.cuisines = List.copyOf(cuisines);
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.menu = List.copyOf(menu);
        this.overallRating = overallRating;
        this.ratings = List.copyOf(ratings);
    }

    /**
     * Returns the truck's name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the truck's cuisines.
     *
     * @return an unmodifiable list of cuisines
     */
    public List<String> getCuisines() {
        return cuisines;
    }

    /**
     * Returns the cheapest price on the menu.
     *
     * @return the minimum price, or null if the menu is empty
     */
    public BigDecimal getMinPrice() {
        return minPrice;
    }

    /**
     * Returns the most expensive price on the menu.
     *
     * @return the maximum price, or null if the menu is empty
     */
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    /**
     * Returns the truck's menu.
     *
     * @return an unmodifiable list of menu items; empty if there are none
     */
    public List<TruckMenuItem> getMenu() {
        return menu;
    }

    /**
     * Returns the average overall rating, shown next to the truck's name.
     *
     * @return the overall rating
     */
    public CategoryRating getOverallRating() {
        return overallRating;
    }

    /**
     * Returns the average rating in each category, including the overall rating.
     *
     * @return an unmodifiable list with one rating per category
     */
    public List<CategoryRating> getRatings() {
        return ratings;
    }
}
