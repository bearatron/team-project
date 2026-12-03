package data_access;

import entities.FoodTruck;
import entities.User;

/**
 * A persistent storage for food trucks.
 */
public interface FoodTruckStorage {

    /**
     * Saves the given truck replacing the current version.
     *
     * @param truck the truck to be saved, saving the user as well
     * @param owner the owner of the truck
     * @return weather or not the truck was stored (can fail if user does not exist)
     */
    boolean saveFoodTruck(FoodTruck truck, User owner);

    /**
     * Deletes the given food truck from the storage.
     *
     * @param truck the truck to delete
     */
    void deleteFoodTruck(FoodTruck truck);

    /**
     * Loads the truck with the given name or returns {@code null}.
     *
     * @param name the name of the truck to load
     * @return the food truck with the given name, or null if it is not stored
     */
    FoodTruck loadFoodTruck(String name);
}
