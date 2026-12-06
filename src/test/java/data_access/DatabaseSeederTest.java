package data_access;

import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseSeederTest {
    private InMemoryStorage storage;

    @BeforeEach
    void setUp() {
        storage = new InMemoryStorage();
    }

    private DatabaseSeeder seederFor(String resource) {
        return new DatabaseSeeder(storage, storage, resource);
    }

    @Test
    void seedSavesEveryTruckInTheCsv() {
        seederFor("/seed/trucks.csv").seed();

        assertEquals(2, storage.loadAllTrucks().size());
        assertNotNull(storage.loadFoodTruck("The Blue Truck"));
        assertNotNull(storage.loadFoodTruck("Furusato"));
    }

    @Test
    void seedReadsLocationAndCuisines() {
        seederFor("/seed/trucks.csv").seed();

        final FoodTruck truck = storage.loadFoodTruck("The Blue Truck");
        assertEquals(43.66063, truck.getLocation().getLatitude());
        assertEquals(-79.39705, truck.getLocation().getLongitude());
        assertEquals(List.of("Canadian", "Fast Food"), truck.getCuisineType());
    }

    @Test
    void emptyCuisinesGiveEmptyList() {
        seederFor("/seed/trucks.csv").seed();

        assertTrue(storage.loadFoodTruck("Furusato").getCuisineType().isEmpty());
    }

    @Test
    void seedCreatesEachOwnerAsAnOwnerOfTheirTruck() {
        seederFor("/seed/trucks.csv").seed();

        final User owner = storage.loadUser("blue_owner");
        assertNotNull(owner);
        assertEquals(UserType.OWNER, owner.getUserType());
        assertEquals("The Blue Truck", storage.getTruckByOwner(owner).getName());
    }

    @Test
    void seedingTwiceDoesNotSaveAgain() {
        final DatabaseSeeder seeder = seederFor("/seed/trucks.csv");
        seeder.seed();
        seeder.seed();

        assertEquals(2, storage.saveCount);
        assertEquals(2, storage.loadAllTrucks().size());
    }

    @Test
    void seedDoesNotOverwriteAStoredTruck() {
        final User owner = new User("blue_owner", UserType.OWNER);
        storage.newUser(owner, "pw");
        final FoodTruck stored = new FoodTruck("The Blue Truck",
                new Location(0, 0), List.of("Thai"), List.of());
        stored.addMenuItem(new MenuItem("Pad Thai", "Noodles", new BigDecimal("12.00")));
        storage.saveFoodTruck(stored, owner);

        seederFor("/seed/trucks.csv").seed();

        final FoodTruck truck = storage.loadFoodTruck("The Blue Truck");
        assertEquals(List.of("Thai"), truck.getCuisineType());
        assertEquals(1, truck.getMenu().size());
    }

    @Test
    void columnsCanBeInAnyOrder() {
        seederFor("/seed/trucks_reordered.csv").seed();

        final FoodTruck truck = storage.loadFoodTruck("The Blue Truck");
        assertNotNull(truck);
        assertEquals(43.66063, truck.getLocation().getLatitude());
        assertEquals(List.of("Canadian"), truck.getCuisineType());
        assertNotNull(storage.loadUser("blue_owner"));
    }

    @Test
    void missingResourceThrows() {
        final DatabaseSeeder seeder = seederFor("/seed/does_not_exist.csv");

        final IllegalStateException error = assertThrows(IllegalStateException.class, seeder::seed);
        assertTrue(error.getMessage().contains("does_not_exist.csv"));
    }

    @Test
    void missingColumnThrows() {
        final DatabaseSeeder seeder = seederFor("/seed/trucks_missing_column.csv");

        final IllegalStateException error = assertThrows(IllegalStateException.class, seeder::seed);
        assertTrue(error.getMessage().contains("'owner'"));
    }

    @Test
    void invalidNumberThrowsWithLineNumber() {
        final DatabaseSeeder seeder = seederFor("/seed/trucks_bad_number.csv");

        final IllegalStateException error = assertThrows(IllegalStateException.class, seeder::seed);
        assertTrue(error.getMessage().contains("line 3"));
        assertTrue(error.getMessage().contains("'latitude'"));
    }

    @Test
    void wrongNumberOfValuesThrowsWithLineNumber() {
        final DatabaseSeeder seeder = seederFor("/seed/trucks_wrong_value_count.csv");

        final IllegalStateException error = assertThrows(IllegalStateException.class, seeder::seed);
        assertTrue(error.getMessage().contains("line 2"));
    }

    @Test
    void clearFoodTrucksRemovesEveryTruck() {
        final DatabaseSeeder seeder = seederFor("/seed/trucks.csv");
        seeder.seed();

        seeder.clearFoodTrucks();

        assertTrue(storage.loadAllTrucks().isEmpty());
        assertNull(storage.loadFoodTruck("The Blue Truck"));
    }

    @Test
    void clearThenSeedRestoresTheCsvData() {
        final DatabaseSeeder seeder = seederFor("/seed/trucks.csv");
        seeder.seed();

        seeder.clearFoodTrucks();
        seeder.seed();

        assertEquals(2, storage.loadAllTrucks().size());
        assertEquals(List.of("Canadian", "Fast Food"),
                storage.loadFoodTruck("The Blue Truck").getCuisineType());
    }
}
