package app;

import data_access.FoodTruckStorage;
import data_access.UserStorage;
import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;

import java.util.List;

/**
 * Temporary: fills an empty storage with sample food trucks and their owners.
 * Remove once owners can register trucks through signup.
 */
public class DatabaseSeeder {
    private static final String SEED_PASSWORD = "password";

    private static final List<SeedTruck> SEED_TRUCKS = List.of(
            new SeedTruck("The Blue Truck", "blue_truck_owner", 43.66063, -79.39705),
            new SeedTruck("Luchi Food Truck", "luchi_owner", 43.66090, -79.39716),
            new SeedTruck("Ali's Wrap", "alis_wrap_owner", 43.65976, -79.39668),
            new SeedTruck("The Brown Truck", "brown_truck_owner", 43.66289, -79.39797));

    private final UserStorage userStorage;
    private final FoodTruckStorage foodTruckStorage;

    /**
     * Creates a seeder that writes to the given storages.
     *
     * @param userStorage the storage to add the owners to
     * @param foodTruckStorage the storage to add the trucks to
     */
    public DatabaseSeeder(UserStorage userStorage, FoodTruckStorage foodTruckStorage) {
        this.userStorage = userStorage;
        this.foodTruckStorage = foodTruckStorage;
    }

    /**
     * Saves each sample truck and its owner, skipping trucks that are already stored
     * so that reviews and menu items added since are not overwritten.
     */
    public void seed() {
        for (SeedTruck seedTruck : SEED_TRUCKS) {
            if (foodTruckStorage.loadFoodTruck(seedTruck.name()) != null) {
                continue;
            }

            final User owner = new User(seedTruck.owner(), UserType.OWNER);
            // returns false if the owner already exists, which is fine
            userStorage.newUser(owner, SEED_PASSWORD);

            final FoodTruck truck = new FoodTruck(seedTruck.name(),
                    new Location(seedTruck.latitude(), seedTruck.longitude()),
                    List.of(), List.of());
            foodTruckStorage.saveFoodTruck(truck, owner);
        }
    }

    /**
     * A sample truck to store.
     *
     * @param name the truck's name
     * @param owner the owner's username
     * @param latitude the truck's latitude
     * @param longitude the truck's longitude
     */
    private record SeedTruck(String name, String owner, double latitude, double longitude) {
    }
}
