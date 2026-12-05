package data_access;

import entities.FoodTruck;
import entities.Location;
import entities.User;
import org.apache.commons.lang3.tuple.Pair;
import use_case.map.MapDataAccessInterface;
import use_case.map.TruckMapInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * DAO for the Map Use Case that reads food trucks from a {@link FoodTruckStorage}.
 * The truck's name is used as its id, since names are unique in the storage.
 */
public class DatabaseMapDataAccessObject implements MapDataAccessInterface {
    private final FoodTruckStorage foodTruckStorage;

    /**
     * Creates a DAO that loads truck map info from the given storage.
     *
     * @param foodTruckStorage the storage to load trucks from
     */
    public DatabaseMapDataAccessObject(FoodTruckStorage foodTruckStorage) {
        this.foodTruckStorage = foodTruckStorage;
    }

    @Override
    public List<TruckMapInfo> getAllTruckMapInfo() {
        final List<TruckMapInfo> result = new ArrayList<>();
        for (Pair<FoodTruck, User> truckOwnerPair : foodTruckStorage.loadAllTrucks()) {
            final FoodTruck truck = truckOwnerPair.getLeft();
            if (truck == null || truck.getLocation() == null) {
                continue;
            }
            final Location location = truck.getLocation();
            result.add(new TruckMapInfo(
                    truck.getName(),
                    location.getLatitude(),
                    location.getLongitude()));
        }
        // loadAllTrucks returns a Set, so sort to keep the order stable between loads
        result.sort(Comparator.comparing(TruckMapInfo::name, String.CASE_INSENSITIVE_ORDER));
        return result;
    }
}
