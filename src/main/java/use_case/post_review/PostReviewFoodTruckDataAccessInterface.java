package use_case.post_review;

import entities.FoodTruck;

/**
 * Data access interface for the Post a Review use case.
 */
public interface PostReviewFoodTruckDataAccessInterface {

    /**
     * Returns the food truck with the given name.
     *
     * @param truckName the truck's name, which identifies it
     * @return the truck, or null if there is no such truck
     */
    FoodTruck getTruck(String truckName);

    /**
     * Saves the given food truck, including its reviews.
     *
     * @param truck the food truck to save
     */
    void save(FoodTruck truck);
}
