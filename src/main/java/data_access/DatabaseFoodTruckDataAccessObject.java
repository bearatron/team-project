package data_access;

import entities.FoodTruck;
import entities.User;
import entities.UserType;
import use_case.add_menu_item.AddMenuItemDataAccessInterface;
import use_case.current_user.CurrentUserDataAccessInterface;
import use_case.edit_cuisine.EditCuisineDataAccessInterface;
import use_case.edit_menu_item.EditMenuItemDataAccessInterface;
import use_case.remove_menu_item.RemoveMenuItemDataAccessInterface;
import use_case.reply_to_review.ReplyToReviewDataAccessInterface;
import use_case.sort_reviews.SortReviewsDataAccessInterface;
import use_case.sort_reviews.TruckNotFoundException;
import use_case.view_owner_cuisine.ViewOwnerCuisineDataAccessInterface;
import use_case.view_owner_menu.ViewOwnerMenuDataAccessInterface;

/**
 * Stores owners' food trucks in the database for the owner use cases. It adapts
 * the database, which looks trucks up by {@link User}, to the use cases'
 * interfaces, which look them up by username.
 */
public class DatabaseFoodTruckDataAccessObject
        implements AddMenuItemDataAccessInterface, RemoveMenuItemDataAccessInterface,
        EditMenuItemDataAccessInterface, ViewOwnerMenuDataAccessInterface,
        EditCuisineDataAccessInterface, ViewOwnerCuisineDataAccessInterface,
        SortReviewsDataAccessInterface, ReplyToReviewDataAccessInterface {

    private final FoodTruckStorage truckStorage;
    private final UserStorage userStorage;
    private final CurrentUserDataAccessInterface currentUser;

    /**
     * Creates a data access object backed by the given storage.
     *
     * @param truckStorage where trucks are stored, for example the DataBase
     * @param userStorage where users are stored, for example the DataBase
     * @param currentUser tells which user is logged in, so saved trucks get the right owner
     */
    public DatabaseFoodTruckDataAccessObject(FoodTruckStorage truckStorage,
                                             UserStorage userStorage,
                                             CurrentUserDataAccessInterface currentUser) {
        this.truckStorage = truckStorage;
        this.userStorage = userStorage;
        this.currentUser = currentUser;
    }

    /**
     * Returns the food truck owned by the given user.
     *
     * @param username the username of the owner
     * @return the owner's food truck, or null if the user does not exist, is not
     *     an owner, or has no truck
     */
    @Override
    public FoodTruck getTruckByOwner(String username) {
        final User owner = userStorage.loadUser(username);
        if (owner == null || owner.getUserType() != UserType.OWNER) {
            return null;
        }
        return truckStorage.getTruckByOwner(owner);
    }

    /**
     * Saves the given food truck, but only if the logged-in user owns it.
     *
     * @param truck the food truck to save
     * @throws IllegalStateException if nobody is logged in, the logged-in user
     *     doesn't own this truck, or the database refuses to save it
     */
    @Override
    public void save(FoodTruck truck) {
        final User owner = currentUser.getCurrentUser();
        if (!ownsTruck(owner, truck) || !truckStorage.saveFoodTruck(truck, owner)) {
            throw new IllegalStateException(
                    "The truck can only be saved by its logged-in owner.");
        }
    }

    private boolean ownsTruck(User user, FoodTruck truck) {
        if (user == null) {
            return false;
        }
        final FoodTruck usersTruck = truckStorage.getTruckByOwner(user);
        return usersTruck != null && usersTruck.getName().equalsIgnoreCase(truck.getName());
    }

    @Override
    public User getUser(String username) {
        return userStorage.loadUser(username);
    }

    @Override
    public FoodTruck getTruckByName(String truckName) {
        return truckStorage.loadFoodTruck(truckName);
    }

    @Override
    public FoodTruck findByName(String truckName) {
        final FoodTruck truck = truckStorage.loadFoodTruck(truckName);
        if (truck == null) {
            throw new TruckNotFoundException(truckName);
        }
        return truck;
    }
}
