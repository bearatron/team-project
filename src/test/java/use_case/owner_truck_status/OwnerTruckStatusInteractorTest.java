package use_case.owner_truck_status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import data_access.DataBase;
import data_access.DatabaseOwnerTruckStatusDataAccessObject;
import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.owner_truck_status.OwnerTruckStatusOutputData.Status;

class OwnerTruckStatusInteractorTest {
    private static final User OWNER = new User("owner", UserType.OWNER);
    private static final User REVIEWER = new User("reviewer", UserType.REVIEWER);

    @Test
    void reportsAssignmentWhenTruckDetailsAreUnavailable(@TempDir Path directory) throws SQLException {
        final String path = directory.resolve("assignment.db").toString();
        final DataBase database = new DataBase(path);
        database.initialize();
        assertTrue(database.newUser(OWNER, "owner-password"));
        final OwnerTruckStatusDataAccessInterface storage = new DatabaseOwnerTruckStatusDataAccessObject(database);
        assertEquals(Status.UNASSIGNED, query(OWNER, storage));

        assertTrue(database.saveFoodTruck(new FoodTruck("Campus Tacos", Location.CAMPUS_CENTER,
                List.of(), List.of()), OWNER));
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + path);
             var statement = connection.createStatement()) {
            statement.executeUpdate("DROP TABLE reviews");
        }

        assertEquals(Status.ASSIGNED, query(OWNER, storage));
    }

    @Test
    void distinguishesLookupFailureFromAnUnassignedTruck() {
        assertEquals(Status.UNAVAILABLE, query(OWNER, owner -> {
            throw new IllegalStateException("Unavailable");
        }));
    }

    @Test
    void skipsLookupForGuestsAndReviewers() {
        final OwnerTruckStatusDataAccessInterface disallowed = owner -> fail("Unexpected assignment lookup");
        assertEquals(Status.NOT_OWNER, query(null, disallowed));
        assertEquals(Status.NOT_OWNER, query(REVIEWER, disallowed));
    }

    private static Status query(User user, OwnerTruckStatusDataAccessInterface storage) {
        final AtomicReference<OwnerTruckStatusOutputData> output = new AtomicReference<>();
        final OwnerTruckStatusInputBoundary interactor = new OwnerTruckStatusInteractor(storage, output::set);
        interactor.execute(new OwnerTruckStatusInputData(user));
        return output.get().status();
    }
}
