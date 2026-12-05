package use_case.view_owner_cuisine;

import entities.FoodTruck;

/**
 * DAO interface for the View Owner Cuisine Use Case.
 */
public interface ViewOwnerCuisineDataAccessInterface {

    /**
     * Returns the food truck owned by the given user.
     *
     * @param username the username of the owner
     * @return the owner's food truck, or null if the user has no truck
     */
    FoodTruck getTruckByOwner(String username);
}
