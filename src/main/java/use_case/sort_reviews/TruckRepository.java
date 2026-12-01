package use_case.sort_reviews;

import entities.FoodTruck;
import java.util.Optional;

/**
 * Gives the use case access to stored food trucks.
 */
public interface TruckRepository {
    /**
     * Finds a truck by its identifier.
     *
     * @param truckId the identifier of the truck; not {@code null}
     * @return the truck, or an empty {@code Optional} if no truck has that
     *     identifier
     */
    Optional<FoodTruck> findById(String truckId);
}
