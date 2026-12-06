package use_case.view_reviews;

import entities.FoodTruck;

/**
 * Data access needed by the View Reviews use case.
 */
public interface ViewReviewsDataAccessInterface {

    /**
     * Finds a truck by its name.
     *
     * @param truckName the name of the truck
     * @return the truck, or {@code null} if there is no truck with that name
     */
    FoodTruck getTruckByName(String truckName);
}
