package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

class DatabaseBrowseTrucksDataAccessObjectTest {
    private InMemoryStorage storage;
    private DatabaseBrowseTrucksDataAccessObject dataAccessObject;

    @BeforeEach
    void setUp() {
        storage = new InMemoryStorage();
        dataAccessObject = new DatabaseBrowseTrucksDataAccessObject(storage);
    }

    private FoodTruck addTruck(String name) {
        final User owner = new User(name + "_owner", UserType.OWNER);
        storage.newUser(owner, "pw");
        final FoodTruck truck = new FoodTruck(name, new Location(43.66, -79.39),
                List.of("Thai"), List.of());
        storage.saveFoodTruck(truck, owner);
        return truck;
    }

    @Test
    void emptyStorageGivesNoTrucks() {
        assertTrue(dataAccessObject.getAllTrucks().isEmpty());
    }

    @Test
    void getAllTrucksReturnsEveryTruck() {
        addTruck("Furusato");
        addTruck("Ali's Wrap");

        final List<String> names = dataAccessObject.getAllTrucks().stream()
                .map(FoodTruck::getName)
                .sorted()
                .toList();
        assertEquals(List.of("Ali's Wrap", "Furusato"), names);
    }

    @Test
    void getAllTrucksSkipsMissingTrucks() {
        addTruck("Furusato");
        storage.putRaw("broken", Pair.of(null, new User("broken_owner", UserType.OWNER)));

        assertEquals(1, dataAccessObject.getAllTrucks().size());
    }

    @Test
    void getTruckFindsTruckByName() {
        final FoodTruck truck = addTruck("Furusato");

        assertEquals(truck, dataAccessObject.getTruck("Furusato"));
    }

    @Test
    void getTruckReturnsNullForUnknownName() {
        assertNull(dataAccessObject.getTruck("Ghost Truck"));
    }
}
