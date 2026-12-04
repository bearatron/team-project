package data_access;

import entities.FoodTruck;
import entities.User;
import use_case.import_google_reviews.ImportGoogleReviewsFoodTruckDataAccessInterface;
import use_case.post_review.PostReviewFoodTruckDataAccessInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores food trucks in memory for the review use cases, for tests and the
 * local test UI.
 */
public class InMemoryReviewDataAccessObject implements PostReviewFoodTruckDataAccessInterface,
        ImportGoogleReviewsFoodTruckDataAccessInterface {
    private final Map<String, FoodTruck> trucksByName = new HashMap<>();
    private final Map<String, FoodTruck> trucksByOwner = new HashMap<>();

    /**
     * Adds a food truck, optionally linked to its owner.
     *
     * @param truck the truck to add
     * @param ownerUsername the owner's username, or null if it has no owner
     */
    public void addTruck(FoodTruck truck, String ownerUsername) {
        trucksByName.put(truck.getName(), truck);
        if (ownerUsername != null) {
            trucksByOwner.put(ownerUsername, truck);
        }
    }

    @Override
    public FoodTruck getTruck(String truckName) {
        return trucksByName.get(truckName);
    }

    @Override
    public FoodTruck getTruckByOwner(User owner) {
        return trucksByOwner.get(owner.getUserName());
    }

    @Override
    public void save(FoodTruck truck) {
        // Trucks are already stored in the maps, so nothing else is needed.
    }
}
