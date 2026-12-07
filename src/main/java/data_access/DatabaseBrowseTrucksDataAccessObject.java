package data_access;

import entities.FoodTruck;
import entities.User;
import org.apache.commons.lang3.tuple.Pair;
import use_case.list_trucks.ListTrucksDataAccessInterface;
import use_case.view_truck_details.ViewTruckDetailsDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO for browsing trucks (the List Trucks and View Truck Details use cases).
 * It reads food trucks from a {@link FoodTruckStorage}.
 */
public class DatabaseBrowseTrucksDataAccessObject
        implements ListTrucksDataAccessInterface, ViewTruckDetailsDataAccessInterface {
    private final FoodTruckStorage foodTruckStorage;

    /**
     * Creates a DAO that loads trucks from the given storage.
     *
     * @param foodTruckStorage the storage to load trucks from
     */
    public DatabaseBrowseTrucksDataAccessObject(FoodTruckStorage foodTruckStorage) {
        this.foodTruckStorage = foodTruckStorage;
    }

    @Override
    public List<FoodTruck> getAllTrucks() {
        final List<FoodTruck> trucks = new ArrayList<>();
        for (Pair<FoodTruck, User> truckOwnerPair : foodTruckStorage.loadAllTrucks()) {
            if (truckOwnerPair.getLeft() != null) {
                trucks.add(truckOwnerPair.getLeft());
            }
        }
        return trucks;
    }

    @Override
    public FoodTruck getTruck(String name) {
        return foodTruckStorage.loadFoodTruck(name);
    }
}
