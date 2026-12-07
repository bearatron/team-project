package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

class DatabaseFoodTruckDataAccessObjectTest {

    private static final User OWNER = new User("owner", UserType.OWNER);
    // An owner whose truck isn't stored, e.g. if signup saved the user but not the truck
    private static final User OWNER_WITHOUT_TRUCK = new User("new_owner", UserType.OWNER);
    private static final User REVIEWER = new User("reviewer", UserType.REVIEWER);
    private static final User OTHER_OWNER = new User("other_owner", UserType.OWNER);

    private FakeTruckStorage truckStorage;
    private InMemoryCurrentUserDataAccessObject currentUser;
    private DatabaseFoodTruckDataAccessObject dataAccessObject;
    private FoodTruck truck;

    @BeforeEach
    void setUp() {
        truck = new FoodTruck("Test Truck", new Location(0.0, 0.0), List.of("Korean"), List.of());
        truckStorage = new FakeTruckStorage();
        truckStorage.trucksByOwner.put(OWNER, truck);
        truckStorage.trucksByOwner.put(OTHER_OWNER, new FoodTruck(
            "Other Truck", new Location(1.0, 1.0), List.of("Thai"), List.of()));
        currentUser = new InMemoryCurrentUserDataAccessObject();
        dataAccessObject = new DatabaseFoodTruckDataAccessObject(
                truckStorage, new FakeUserStorage(), currentUser);
    }

    // ----- getTruckByOwner -----

    @Test
    void getTruckByOwnerReturnsTheOwnersTruck() {
        assertSame(truck, dataAccessObject.getTruckByOwner("owner"));
    }

    @Test
    void getTruckByOwnerReturnsNullForUnknownUser() {
        assertNull(dataAccessObject.getTruckByOwner("nobody"));
    }

    @Test
    void getTruckByOwnerReturnsNullForReviewer() {
        assertNull(dataAccessObject.getTruckByOwner("reviewer"));
    }

    @Test
    void getTruckByOwnerReturnsNullWhenOwnerHasNoTruck() {
        assertNull(dataAccessObject.getTruckByOwner("new_owner"));
    }

    // ----- save -----

    @Test
    void saveStoresTheTruckUnderTheLoggedInOwner() {
        currentUser.setCurrentUser(OWNER);

        dataAccessObject.save(truck);

        assertSame(truck, truckStorage.savedTruck);
        assertEquals(OWNER, truckStorage.savedOwner);
    }

    @Test
    void saveThrowsWhenNobodyIsLoggedIn() {
        assertThrows(IllegalStateException.class, () -> dataAccessObject.save(truck));
        assertNull(truckStorage.savedTruck);
    }

    @Test
    void saveThrowsWhenAReviewerIsLoggedIn() {
        currentUser.setCurrentUser(REVIEWER);

        assertThrows(IllegalStateException.class, () -> dataAccessObject.save(truck));
        assertNull(truckStorage.savedTruck);
    }

    @Test
    void saveThrowsWhenAnotherOwnerIsLoggedIn() {
        currentUser.setCurrentUser(OTHER_OWNER);

        assertThrows(IllegalStateException.class, () -> dataAccessObject.save(truck));
        assertNull(truckStorage.savedTruck);
    }

    /**
     * A fake user storage that knows two owners and a reviewer.
     */
    private static class FakeUserStorage implements UserStorage {
        private final Map<String, User> users = Map.of(
                "owner", OWNER, "new_owner", OWNER_WITHOUT_TRUCK, "reviewer", REVIEWER);

        @Override
        public boolean newUser(User user, String password) {
            throw new UnsupportedOperationException();
        }

        @Override
        public User loadUser(String username) {
            return users.get(username);
        }

        @Override
        public boolean checkPassword(String username, String password) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * A fake truck storage that keeps trucks in a map and records what was saved.
     * Like the real database, it only saves trucks for owners.
     */
    private static class FakeTruckStorage implements FoodTruckStorage {
        private final Map<User, FoodTruck> trucksByOwner = new HashMap<>();
        private FoodTruck savedTruck;
        private User savedOwner;

        @Override
        public boolean saveFoodTruck(FoodTruck truckToSave, User owner) {
            if (owner.getUserType() != UserType.OWNER) {
                return false;
            }
            savedTruck = truckToSave;
            savedOwner = owner;
            return true;
        }

        @Override
        public FoodTruck getTruckByOwner(User owner) {
            return trucksByOwner.get(owner);
        }

        @Override
        public void deleteFoodTruck(FoodTruck truckToDelete) {
            throw new UnsupportedOperationException();
        }

        @Override
        public FoodTruck loadFoodTruck(String name) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Pair<FoodTruck, User>> loadAllTrucks() {
            throw new UnsupportedOperationException();
        }
    }
}
