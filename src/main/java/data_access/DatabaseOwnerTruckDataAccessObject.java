package data_access;

import entities.FoodTruck;
import entities.User;
import entities.UserType;
import use_case.update_truck_location.UpdateTruckLocationDataAccessInterface;
import use_case.view_owner_location.ViewOwnerLocationDataAccessInterface;

/**
 * DAO for owner use cases that read and save the owner's own truck through
 * the database storage interfaces.
 */
public class DatabaseOwnerTruckDataAccessObject
        implements ViewOwnerLocationDataAccessInterface, UpdateTruckLocationDataAccessInterface {

    private final FoodTruckStorage foodTruckStorage;
    private final UserStorage userStorage;

    /**
     * Creates a DAO backed by the given storages.
     *
     * @param foodTruckStorage the storage trucks are loaded from and saved to
     * @param userStorage the storage owners are loaded from
     */
    public DatabaseOwnerTruckDataAccessObject(FoodTruckStorage foodTruckStorage,
                                              UserStorage userStorage) {
        this.foodTruckStorage = foodTruckStorage;
        this.userStorage = userStorage;
    }

    @Override
    public FoodTruck getTruckByOwner(String username) {
        final User owner = loadOwner(username);
        FoodTruck truck = null;
        if (owner != null) {
            truck = foodTruckStorage.getTruckByOwner(owner);
        }
        return truck;
    }

    @Override
    public void saveTruck(String username, FoodTruck truck) {
        final User owner = loadOwner(username);
        if (owner == null || !foodTruckStorage.saveFoodTruck(truck, owner)) {
            throw new IllegalStateException("Could not save the truck for " + username);
        }
    }

    /**
     * Loads the user with the given username if they are an owner.
     *
     * @param username the username to look up
     * @return the owner, or null if there is no such user or they are not an owner
     */
    private User loadOwner(String username) {
        final User user = userStorage.loadUser(username);
        User owner = null;
        if (user != null && user.getUserType() == UserType.OWNER) {
            owner = user;
        }
        return owner;
    }
}
