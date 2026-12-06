package use_case.edit_cuisine;

import entities.FoodTruck;

/**
 * DAO interface for the Edit Cuisine Use Case.
 */
public interface EditCuisineDataAccessInterface {

    /**
     * Returns the food truck owned by the given user.
     *
     * @param username the username of the owner
     * @return the owner's food truck, or null if the user has no truck
     */
    FoodTruck getTruckByOwner(String username);

    /**
     * Saves the given food truck, including any changes to its cuisines.
     *
     * @param truck the food truck to save
     */
    void save(FoodTruck truck);
}
