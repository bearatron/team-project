package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

class DatabaseOwnerTruckDataAccessObjectTest {

    private static final String OWNER = "owner";

    private InMemoryStorage storage;
    private DatabaseOwnerTruckDataAccessObject dao;
    private FoodTruck truck;

    @BeforeEach
    void setUp() {
        storage = new InMemoryStorage();
        final User owner = new User(OWNER, UserType.OWNER);
        storage.newUser(owner, "password");
        truck = new FoodTruck("Test Truck", new Location(43.66, -79.39),
                List.of("Korean"), List.of());
        storage.saveFoodTruck(truck, owner);
        dao = new DatabaseOwnerTruckDataAccessObject(storage, storage);
    }

    @Test
    void getTruckByOwnerReturnsOwnersTruck() {
        assertSame(truck, dao.getTruckByOwner(OWNER));
    }

    @Test
    void getTruckByOwnerReturnsNullForUnknownUser() {
        assertNull(dao.getTruckByOwner("nobody"));
    }

    @Test
    void getTruckByOwnerReturnsNullForReviewer() {
        storage.newUser(new User("reviewer", UserType.REVIEWER), "password");

        assertNull(dao.getTruckByOwner("reviewer"));
    }

    @Test
    void getTruckByOwnerReturnsNullForOwnerWithoutTruck() {
        storage.newUser(new User("new_owner", UserType.OWNER), "password");

        assertNull(dao.getTruckByOwner("new_owner"));
    }

    @Test
    void saveTruckStoresNewLocation() {
        truck.updateLocation(new Location(43.6629, -79.3957));
        final int savesBefore = storage.saveCount;

        dao.saveTruck(OWNER, truck);

        assertEquals(savesBefore + 1, storage.saveCount);
        assertEquals(new Location(43.6629, -79.3957),
                storage.loadFoodTruck("Test Truck").getLocation());
    }

    @Test
    void saveTruckThrowsForUnknownUser() {
        assertThrows(IllegalStateException.class, () -> dao.saveTruck("nobody", truck));
    }
}
