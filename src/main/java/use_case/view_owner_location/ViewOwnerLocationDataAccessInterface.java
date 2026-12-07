package use_case.view_owner_location;

import entities.FoodTruck;

/**
 * DAO interface for the View Owner Location Use Case.
 */
public interface ViewOwnerLocationDataAccessInterface {

    /**
     * Returns the food truck owned by the given user.
     *
     * @param username the username of the owner
     * @return the owner's food truck, or null if the user is not an owner or has no truck
     */
    FoodTruck getTruckByOwner(String username);
}
