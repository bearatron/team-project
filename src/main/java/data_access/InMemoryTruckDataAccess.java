package data_access;

import entities.FoodTruck;
import java.util.HashMap;
import java.util.Map;
import use_case.sort_reviews.SortReviewsDataAccessInterface;
import use_case.sort_reviews.TruckNotFoundException;

/**
 * Keeps food trucks in memory, found by an identifier.
 * This lets the app run without a database. It can be replaced by another
 * implementation of the same interface without changing the use case.
 */
public class InMemoryTruckDataAccess implements SortReviewsDataAccessInterface {
    private final Map<String, FoodTruck> trucks = new HashMap<>();
    /**
     * Stores a truck under an identifier, replacing any truck already stored
     * under it.
     *
     * @param truckId the identifier to store the truck under; not {@code null}
     * @param truck the truck to store; not {@code null}
     */

    public void save(String truckId, FoodTruck truck) {
        trucks.put(truckId, truck);
    }
    /**
     * Finds a truck by its identifier.
     *
     * @param truckId the identifier of the truck
     * @return the truck; never {@code null}
     * @throws TruckNotFoundException if no truck has that identifier
     */

    @Override
    public FoodTruck findById(String truckId) {
        FoodTruck truck = trucks.get(truckId);
        if (truck == null) {
            throw new TruckNotFoundException(truckId);
        }
        return truck;
    }
}