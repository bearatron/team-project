package use_case.sort_reviews;

import entities.FoodTruck;

import java.util.Optional;

public interface TruckRepository {
    Optional<FoodTruck> findById(String truckId);
}
