package use_case.sort_reviews;

import entities.FoodTruck;

/**
 * Gives the sort-reviews use case access to stored food trucks.
 * The use case owns this interface, and the data access layer implements it,
 * meaning the use case never depends on how trucks are stored.
 */

public interface SortReviewsDataAccessInterface {

    /**
     * Gives the sort-reviews use case access to stored food trucks.
     * The use case owns this interface, and the data access layer implements it,
     * meaning the use case never depends on how trucks are stored.
     */
    FoodTruck getTruckByName(String truckName);

    /**
     * Finds a truck by its identifier.
     *
     * @param truckName the identifier of the truck
     * @return the truck
     * @throws TruckNotFoundException if the identifier does not exist
     */
    FoodTruck findByName(String truckName);
}