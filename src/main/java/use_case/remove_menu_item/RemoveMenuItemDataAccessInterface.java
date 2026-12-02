package use_case.remove_menu_item;

import entities.FoodTruck;

/**
 * DAO interface for the Remove Menu Item Use Case.
 */
public interface RemoveMenuItemDataAccessInterface {

    /**
     * Returns the food truck owned by the given user.
     *
     * @param username the username of the owner
     * @return the owner's food truck, or null if the user has no truck
     */
    FoodTruck getTruckByOwner(String username);

    /**
     * Saves the given food truck.
     *
     * @param truck the food truck to save
     */
    void save(FoodTruck truck);
}
