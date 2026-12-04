package use_case.import_google_reviews;

import entities.FoodTruck;
import entities.User;

/**
 * Data access interface for the Import Google Maps Reviews use case.
 */
public interface ImportGoogleReviewsFoodTruckDataAccessInterface {

    /**
     * Returns the food truck owned by the given user.
     *
     * @param owner the truck's owner
     * @return the owner's food truck, or null if they have no truck
     */
    FoodTruck getTruckByOwner(User owner);

    /**
     * Saves the given food truck, including its reviews.
     *
     * @param truck the food truck to save
     */
    void save(FoodTruck truck);
}
