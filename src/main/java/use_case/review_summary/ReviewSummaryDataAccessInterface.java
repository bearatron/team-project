package use_case.review_summary;

import entities.FoodTruck;

/**
 * DAO interface for the Review Summary Use Case.
 */
public interface ReviewSummaryDataAccessInterface {

    /**
     * Returns the food truck with the given name, including its reviews.
     *
     * @param name the truck's name
     * @return the truck, or {@code null} if no truck has that name
     */
    FoodTruck getTruck(String name);
}
