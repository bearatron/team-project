package use_case.create_truck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.DataBase;
import data_access.DatabaseCreateTruckDataAccessObject;
import data_access.InMemoryCurrentUserDataAccessObject;
import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CreateTruckInteractorTest {
    private static final User OWNER = new User("owner", UserType.OWNER);
    private static final User OTHER_OWNER = new User("other-owner", UserType.OWNER);
    private static final Location EXISTING_LOCATION = new Location(43.66, -79.39);

    @TempDir
    private Path directory;
    private String path;
    private DataBase database;

    @BeforeEach
    void initialize() {
        path = directory.resolve("assignment.db").toString();
        database = new DataBase(path);
        database.initialize();
        assertTrue(database.newUser(OWNER, "owner-password"));
        assertTrue(database.newUser(OTHER_OWNER, "other-password"));
    }

    @Test
    void assignsTheRequestedTruckAndPersistsItAcrossSessions() {
        final CreateTruckInteractor createTruck = createInteractor(OWNER);
        assertEquals(CreateTruckResult.CREATED, createTruck.execute("  Taco Town  "));

        final FoodTruck truck = new DataBase(path).getTruckByOwner(OWNER);
        assertEquals("Taco Town", truck.getName());
        assertEquals(new Location(43.6629, -79.3957), truck.getLocation());
        assertEquals(CreateTruckResult.ALREADY_ASSIGNED, createTruck.execute("Another Truck"));
        assertEquals(1, database.loadAllTrucks().size());
    }

    @Test
    void rejectsDuplicateNamesWithoutChangingTheExistingTruck() {
        final FoodTruck existing = seedTruck("Taco Town", OTHER_OWNER);

        assertEquals(CreateTruckResult.NAME_TAKEN, createInteractor(OWNER).execute(" tAcO tOwN "));

        assertEquals(existing, database.getTruckByOwner(OTHER_OWNER));
        assertNull(database.getTruckByOwner(OWNER));
        assertEquals(1, database.loadAllTrucks().size());
    }

    @Test
    void choosesTheFirstAvailableNumberWhenTheNameIsBlank() {
        seedTruck("food truck 1", OTHER_OWNER);

        assertEquals(CreateTruckResult.CREATED, createInteractor(OWNER).execute("  "));

        assertEquals("Food Truck 2", database.getTruckByOwner(OWNER).getName());
    }

    @Test
    void requiresAnOwnerSession() {
        assertEquals(CreateTruckResult.OWNER_REQUIRED, createInteractor(null).execute("Taco Town"));
        final User reviewer = new User("reviewer", UserType.REVIEWER);
        assertEquals(CreateTruckResult.OWNER_REQUIRED, createInteractor(reviewer).execute("Taco Town"));
        assertTrue(database.loadAllTrucks().isEmpty());
    }

    @Test
    void simultaneousAssignmentsOnSeparateConnectionsGiveAnOwnerOnlyOneTruck() throws Exception {
        final CreateTruckInteractor first = createInteractor(OWNER);
        final CreateTruckInteractor second = createInteractor(OWNER);
        final CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            final var firstResult = executor.submit(() -> {
                start.await();
                return first.execute("Taco Town");
            });
            final var secondResult = executor.submit(() -> {
                start.await();
                return second.execute("Burrito City");
            });
            start.countDown();
            assertEquals(Set.of(CreateTruckResult.CREATED, CreateTruckResult.ALREADY_ASSIGNED),
                    Set.of(firstResult.get(10, TimeUnit.SECONDS), secondResult.get(10, TimeUnit.SECONDS)));
        }
        assertEquals(1, database.loadAllTrucks().size());
    }

    private CreateTruckInteractor createInteractor(User user) {
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        session.setCurrentUser(user);
        return new CreateTruckInteractor(session, new DatabaseCreateTruckDataAccessObject(new DataBase(path)));
    }

    private FoodTruck seedTruck(String name, User owner) {
        final FoodTruck truck = new FoodTruck(name, EXISTING_LOCATION, List.of("Mexican"), List.of());
        assertTrue(database.saveFoodTruck(truck, owner));
        return truck;
    }
}
