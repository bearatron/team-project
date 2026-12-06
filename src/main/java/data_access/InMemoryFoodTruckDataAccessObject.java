package data_access;

import entities.FoodTruck;
import use_case.add_menu_item.AddMenuItemDataAccessInterface;
import use_case.edit_cuisine.EditCuisineDataAccessInterface;
import use_case.edit_menu_item.EditMenuItemDataAccessInterface;
import use_case.remove_menu_item.RemoveMenuItemDataAccessInterface;
import use_case.view_owner_cuisine.ViewOwnerCuisineDataAccessInterface;
import use_case.view_owner_menu.ViewOwnerMenuDataAccessInterface;
import use_case.view_reviews.ViewReviewsDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores food trucks in memory, keyed by owner username.
 */
public class InMemoryFoodTruckDataAccessObject
        implements AddMenuItemDataAccessInterface, RemoveMenuItemDataAccessInterface,
        EditMenuItemDataAccessInterface, ViewOwnerMenuDataAccessInterface,
        EditCuisineDataAccessInterface, ViewOwnerCuisineDataAccessInterface,
        ViewReviewsDataAccessInterface {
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

    @Override
    public FoodTruck getTruckByName(String truckName) {
        return null;
    }
}