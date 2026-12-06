package data_access;

import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.map.TruckMapInfo;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseMapDataAccessObjectTest {
    private InMemoryStorage storage;
    private DatabaseMapDataAccessObject dataAccessObject;

    @BeforeEach
    void setUp() {
        storage = new InMemoryStorage();
        dataAccessObject = new DatabaseMapDataAccessObject(storage);
    }

    private void addTruck(String name, double latitude, double longitude) {
        final User owner = new User(name + "_owner", UserType.OWNER);
        storage.newUser(owner, "pw");
        storage.saveFoodTruck(
                new FoodTruck(name, new Location(latitude, longitude), List.of(), List.of()),
                owner);
    }

    @Test
    void emptyStorageGivesEmptyList() {
        assertTrue(dataAccessObject.getAllTruckMapInfo().isEmpty());
    }

    @Test
    void convertsTruckNameAndLocation() {
        addTruck("Furusato", 43.66574, -79.39916);

        assertEquals(List.of(new TruckMapInfo("Furusato", 43.66574, -79.39916)),
                dataAccessObject.getAllTruckMapInfo());
    }

    @Test
    void trucksAreSortedByNameIgnoringCase() {
        addTruck("pita Express", 1, 1);
        addTruck("Ali's Wrap", 2, 2);
        addTruck("Furusato", 3, 3);

        final List<String> names = dataAccessObject.getAllTruckMapInfo().stream()
                .map(TruckMapInfo::name)
                .toList();
        assertEquals(List.of("Ali's Wrap", "Furusato", "pita Express"), names);
    }

    @Test
    void skipsMissingTrucksAndTrucksWithoutALocation() {
        addTruck("Furusato", 43.66574, -79.39916);
        storage.putRaw("missing", Pair.of(null, null));
        storage.putRaw("No Location", Pair.of(
                new FoodTruck("No Location", null, List.of(), List.of()), null));

        final List<TruckMapInfo> trucks = dataAccessObject.getAllTruckMapInfo();
        assertEquals(1, trucks.size());
        assertEquals("Furusato", trucks.get(0).name());
    }
}
