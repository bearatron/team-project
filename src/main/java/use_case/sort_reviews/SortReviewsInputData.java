package use_case.sort_reviews;

import entities.Category;

/**
 * The data that the user submits to sort a truck's reviews.
 */

public class SortReviewsInputData {
    private final String truckId;
    private final Category category;
    private final SortDirection direction;

    /**
     * Creates the input for sorting a truck's reviews. The values are stored as
     * given and are not validated here. The interactor checks them and reports
     * problems through its output boundary.
     *
     * @param truckId the identifier of the truck whose reviews are sorted
     * @param category the rating category to sort by
     * @param direction whether the highest or the lowest scores come first
     */
    public SortReviewsInputData(String truckId, Category category, SortDirection direction) {
        this.truckId = truckId;
        this.category = category;
        this.direction = direction;
    }

    public String getTruckId() {
        return truckId;
    }

    public Category getCategory() {
        return category;
    }

    public SortDirection getDirection() {
        return direction;
    }
}


