package data_access;

import entities.FoodTruck;
import entities.User;
import use_case.add_menu_item.AddMenuItemDataAccessInterface;
import use_case.reply_to_review.ReplyToReviewDataAccessInterface;
import use_case.sort_reviews.SortReviewsDataAccessInterface;
import use_case.sort_reviews.TruckNotFoundException;
import use_case.edit_cuisine.EditCuisineDataAccessInterface;
import use_case.edit_menu_item.EditMenuItemDataAccessInterface;
import use_case.remove_menu_item.RemoveMenuItemDataAccessInterface;
import use_case.view_owner_cuisine.ViewOwnerCuisineDataAccessInterface;
import use_case.view_owner_menu.ViewOwnerMenuDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores food trucks in memory, keyed by owner username.
 */

public class InMemoryFoodTruckDataAccessObject implements AddMenuItemDataAccessInterface, RemoveMenuItemDataAccessInterface,
        EditMenuItemDataAccessInterface, ViewOwnerMenuDataAccessInterface,
        EditCuisineDataAccessInterface, ViewOwnerCuisineDataAccessInterface,
        SortReviewsDataAccessInterface, ReplyToReviewDataAccessInterface {
    private final Map<String, FoodTruck> trucksByOwner = new HashMap<>();
    private final Map<String, User> usersByUsername = new HashMap<>();

    /**
     * Registers a truck for the given owner.
     *
     * @param username the owner's username
     * @param truck the owner's truck
     */
    public void addTruck(String username, FoodTruck truck) {
        trucksByOwner.put(username, truck);
    }

    /**
     * Registers a user.
     *
     * @param user the user to register
     */
    public void addUser(User user) {
        usersByUsername.put(user.getUserName(), user);
    }

    @Override
    public User getUser(String username) {
        return null;
    }

    @Override
    public FoodTruck getTruckByName(String truckName) {
        return null;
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
    public User getUser(String username) {
        return usersByUsername.get(username);
    }

    @Override
    public FoodTruck getTruckByName(String truckName) {
        for (FoodTruck truck : trucksByOwner.values()) {
            if (truck.getName().equals(truckName)) {
                return truck;
            }
        }
        return null;
    }

    @Override
    public FoodTruck findByName(String truckName) {
        final FoodTruck truck = getTruckByName(truckName);
        if (truck == null) {
            throw new TruckNotFoundException(truckName);
        }
        return truck;
    }

    @Override
    public FoodTruck findByName(String truckName) {
        return null;
    }
}