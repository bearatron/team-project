package data_access;

import entities.FoodTruck;
import use_case.review_summary.ReviewSummaryDataAccessInterface;

/**
 * DAO for the Review Summary Use Case. It reads food trucks, with their reviews,
 * from a {@link FoodTruckStorage}.
 */
public class DatabaseReviewSummaryDataAccessObject implements ReviewSummaryDataAccessInterface {
    private final FoodTruckStorage foodTruckStorage;

    /**
     * Creates a DAO that loads trucks from the given storage.
     *
     * @param foodTruckStorage the storage to load trucks from
     */
    public DatabaseReviewSummaryDataAccessObject(FoodTruckStorage foodTruckStorage) {
        this.foodTruckStorage = foodTruckStorage;
    }

    @Override
    public FoodTruck getTruck(String name) {
        return foodTruckStorage.loadFoodTruck(name);
    }
}
