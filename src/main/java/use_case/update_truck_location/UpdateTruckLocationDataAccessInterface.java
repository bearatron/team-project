package use_case.update_truck_location;

import entities.FoodTruck;

/**
 * DAO interface for the Update Truck Location Use Case.
 */
public interface UpdateTruckLocationDataAccessInterface {

    /**
     * Returns the food truck owned by the given user.
     *
     * @param username the username of the owner
     * @return the owner's food truck, or null if the user is not an owner or has no truck
     */
    FoodTruck getTruckByOwner(String username);

    /**
     * Saves the given food truck, including any change to its location.
     *
     * @param username the username of the truck's owner
     * @param truck the food truck to save
     * @throws RuntimeException if the truck could not be saved
     */
    void saveTruck(String username, FoodTruck truck);
}
