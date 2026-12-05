package use_case.edit_truck_location;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import entities.FoodTruck;
import entities.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

class EditTruckLocationInteractorTest {

    private static final String OWNER = "owner";
    private static final double DELTA = 1e-9;

    private FakeDataAccessObject dao;
    private FakePresenter presenter;
    private EditTruckLocationInteractor interactor;
    private FoodTruck truck;

    @BeforeEach
    void setUp() {
        truck = new FoodTruck("Test Truck", new Location(43.66, -79.39),
                List.of("Korean"), List.of());
        dao = new FakeDataAccessObject(OWNER, truck);
        presenter = new FakePresenter();
        interactor = new EditTruckLocationInteractor(dao, presenter);
    }

    // ----- Success -----

    @Test
    void successMovesTruckAndSaves() {
        interactor.execute(new EditTruckLocationInputData(OWNER, 43.6629, -79.3957));

        assertNull(presenter.failMessage);
        assertEquals(new Location(43.6629, -79.3957), truck.getLocation());
        assertSame(truck, dao.savedTruck);
        assertEquals(OWNER, dao.savedOwner);
    }

    @Test
    void successReturnsTruckNameAndSavedLocation() {
        interactor.execute(new EditTruckLocationInputData(OWNER, 43.6629, -79.3957));

        assertEquals("Test Truck", presenter.successData.getTruckName());
        assertEquals(43.6629, presenter.successData.getLatitude(), DELTA);
        assertEquals(-79.3957, presenter.successData.getLongitude(), DELTA);
    }

    @Test
    void successAcceptsBoundaryCoordinates() {
        interactor.execute(new EditTruckLocationInputData(OWNER, 90.0, -180.0));

        assertNull(presenter.failMessage);
        assertEquals(new Location(90.0, -180.0), truck.getLocation());
    }

    // ----- Failures -----

    @Test
    void failsWhenUserHasNoTruck() {
        interactor.execute(new EditTruckLocationInputData("someone else", 43.6629, -79.3957));

        assertEquals(EditTruckLocationInteractor.NO_TRUCK_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
        assertNull(dao.savedTruck);
    }

    @Test
    void failsWhenLatitudeOutOfRange() {
        interactor.execute(new EditTruckLocationInputData(OWNER, 91.0, -79.3957));

        assertEquals(EditTruckLocationInteractor.INVALID_LOCATION_MESSAGE, presenter.failMessage);
        assertEquals(new Location(43.66, -79.39), truck.getLocation());
        assertNull(dao.savedTruck);
    }

    @Test
    void failsWhenLongitudeOutOfRange() {
        interactor.execute(new EditTruckLocationInputData(OWNER, 43.6629, -181.0));

        assertEquals(EditTruckLocationInteractor.INVALID_LOCATION_MESSAGE, presenter.failMessage);
        assertNull(dao.savedTruck);
    }

    @Test
    void failsWhenCoordinateIsNotANumber() {
        interactor.execute(new EditTruckLocationInputData(OWNER, Double.NaN, -79.3957));

        assertEquals(EditTruckLocationInteractor.INVALID_LOCATION_MESSAGE, presenter.failMessage);
    }

    @Test
    void failsWhenSaveThrows() {
        dao.failOnSave = true;

        interactor.execute(new EditTruckLocationInputData(OWNER, 43.6629, -79.3957));

        assertEquals(EditTruckLocationInteractor.SAVE_FAILED_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
    }

    @Test
    void failsWhenLoadThrows() {
        dao.failOnLoad = true;

        interactor.execute(new EditTruckLocationInputData(OWNER, 43.6629, -79.3957));

        assertEquals(EditTruckLocationInteractor.SAVE_FAILED_MESSAGE, presenter.failMessage);
    }

    /**
     * A fake DAO that holds one owner's truck and records what was saved.
     */
    private static class FakeDataAccessObject implements EditTruckLocationDataAccessInterface {
        private final String owner;
        private final FoodTruck truck;
        private FoodTruck savedTruck;
        private String savedOwner;
        private boolean failOnLoad;
        private boolean failOnSave;

        FakeDataAccessObject(String owner, FoodTruck truck) {
            this.owner = owner;
            this.truck = truck;
        }

        @Override
        public FoodTruck getTruckByOwner(String username) {
            if (failOnLoad) {
                throw new IllegalStateException("load failed");
            }
            FoodTruck result = null;
            if (owner.equals(username)) {
                result = truck;
            }
            return result;
        }

        @Override
        public void saveTruck(String username, FoodTruck truckToSave) {
            if (failOnSave) {
                throw new IllegalStateException("save failed");
            }
            savedOwner = username;
            savedTruck = truckToSave;
        }
    }

    /**
     * A fake presenter that records what the interactor sent it.
     */
    private static class FakePresenter implements EditTruckLocationOutputBoundary {
        private EditTruckLocationOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(EditTruckLocationOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}
