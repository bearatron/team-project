package data_access;

import entities.FoodTruck;
import use_case.add_menu_item.AddMenuItemDataAccessInterface;
import use_case.remove_menu_item.RemoveMenuItemDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores food trucks in memory, keyed by owner username.
 */
public class InMemoryFoodTruckDataAccessObject
        implements AddMenuItemDataAccessInterface, RemoveMenuItemDataAccessInterface {
    private final Map<String, FoodTruck> trucksByOwner = new HashMap<>();

    /**
     * Registers a truck for the given owner.
     *
     * @param username the owner's username
     * @param truck the owner's truck
     */
    public void addTruck(String username, FoodTruck truck) {
        trucksByOwner.put(username, truck);
    }

    @Override
    public FoodTruck getTruckByOwner(String username) {
        return trucksByOwner.get(username);
    }

    @Override
    public void save(FoodTruck truck) {
        // Trucks are already stored in the map, so nothing else is needed.
    }
}