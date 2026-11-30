package use_case.sort_reviews;

import entities.Category;

/**
 * The data that the user submits to sort a truck's reviews.
 */

public class SortReviewsInputData {
    private final String truckId;
    private final Category category;
    private final SortDirection direction;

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


