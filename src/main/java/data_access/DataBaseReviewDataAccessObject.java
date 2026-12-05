package data_access;

import entities.FoodTruck;
import entities.User;
import org.apache.commons.lang3.tuple.Pair;
import use_case.import_google_reviews.ImportGoogleReviewsFoodTruckDataAccessInterface;
import use_case.post_review.PostReviewFoodTruckDataAccessInterface;

/**
 * Loads and saves food trucks in the team's database for the review use cases.
 *
 * <p>Following the team's approach, a review is saved by loading its food
 * truck, adding the review to the truck entity, and saving the whole truck.
 */
public class DataBaseReviewDataAccessObject implements PostReviewFoodTruckDataAccessInterface,
        ImportGoogleReviewsFoodTruckDataAccessInterface {
    private final FoodTruckStorage foodTruckStorage;

    /**
     * Creates a data access object backed by the given food truck storage.
     *
     * @param foodTruckStorage the database the trucks are stored in
     */
    public DataBaseReviewDataAccessObject(FoodTruckStorage foodTruckStorage) {
        this.foodTruckStorage = foodTruckStorage;
    }

    @Override
    public FoodTruck getTruck(String truckName) {
        return foodTruckStorage.loadFoodTruck(truckName);
    }

    @Override
    public FoodTruck getTruckByOwner(User owner) {
        return foodTruckStorage.getTruckByOwner(owner);
    }

    /**
     * Saves the given food truck under its existing owner.
     *
     * @param truck the food truck to save
     * @throws IllegalStateException if the truck has no owner in the database
     *     or could not be saved
     */
    @Override
    public void save(FoodTruck truck) {
        final User owner = findOwner(truck.getName());
        if (owner == null) {
            throw new IllegalStateException("No owner is stored for " + truck.getName());
        }
        if (!foodTruckStorage.saveFoodTruck(truck, owner)) {
            throw new IllegalStateException("Could not save " + truck.getName());
        }
    }

    /**
     * Finds the owner of the named truck. The storage can only save a truck
     * together with its owner, but it has no lookup from a truck to its
     * owner, so this searches the list of all trucks and their owners.
     *
     * @param truckName the truck's name, which identifies it
     * @return the truck's owner, or null if the truck is not stored
     */
    private User findOwner(String truckName) {
        for (Pair<FoodTruck, User> truckAndOwner : foodTruckStorage.loadAllTrucks()) {
            final FoodTruck storedTruck = truckAndOwner.getLeft();
            if (storedTruck != null && storedTruck.getName().equals(truckName)) {
                return truckAndOwner.getRight();
            }
        }
        return null;
    }
}
