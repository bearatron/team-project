package use_case.update_truck_location;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import entities.FoodTruck;
import entities.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

class UpdateTruckLocationInteractorTest {

    private static final String OWNER = "owner";
    private static final double DELTA = 1e-9;

    private FakeDataAccessObject dao;
    private FakePresenter presenter;
    private UpdateTruckLocationInteractor interactor;
    private FoodTruck truck;

    @BeforeEach
    void setUp() {
        truck = new FoodTruck("Test Truck", new Location(43.66, -79.39),
                List.of("Korean"), List.of());
        dao = new FakeDataAccessObject(OWNER, truck);
        presenter = new FakePresenter();
        interactor = new UpdateTruckLocationInteractor(dao, presenter);
    }

    // ----- Success -----

    @Test
    void successMovesTruckAndSaves() {
        interactor.execute(new UpdateTruckLocationInputData(OWNER, 43.6629, -79.3957));

        assertNull(presenter.failMessage);
        assertEquals(new Location(43.6629, -79.3957), truck.getLocation());
        assertSame(truck, dao.savedTruck);
        assertEquals(OWNER, dao.savedOwner);
    }

    @Test
    void successReturnsTruckNameAndSavedLocation() {
        interactor.execute(new UpdateTruckLocationInputData(OWNER, 43.6629, -79.3957));

        assertEquals("Test Truck", presenter.successData.getTruckName());
        assertEquals(43.6629, presenter.successData.getLatitude(), DELTA);
        assertEquals(-79.3957, presenter.successData.getLongitude(), DELTA);
    }

    @Test
    void successAcceptsBoundaryCoordinates() {
        interactor.execute(new UpdateTruckLocationInputData(OWNER, 90.0, -180.0));

        assertNull(presenter.failMessage);
        assertEquals(new Location(90.0, -180.0), truck.getLocation());
    }

    // ----- Failures -----

    @Test
    void failsWhenUserHasNoTruck() {
        interactor.execute(new UpdateTruckLocationInputData("someone else", 43.6629, -79.3957));

        assertEquals(UpdateTruckLocationInteractor.NO_TRUCK_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
        assertNull(dao.savedTruck);
    }

    @Test
    void failsWhenLatitudeOutOfRange() {
        interactor.execute(new UpdateTruckLocationInputData(OWNER, 91.0, -79.3957));

        assertEquals(UpdateTruckLocationInteractor.INVALID_LOCATION_MESSAGE, presenter.failMessage);
        assertEquals(new Location(43.66, -79.39), truck.getLocation());
        assertNull(dao.savedTruck);
    }

    @Test
    void failsWhenLongitudeOutOfRange() {
        interactor.execute(new UpdateTruckLocationInputData(OWNER, 43.6629, -181.0));

        assertEquals(UpdateTruckLocationInteractor.INVALID_LOCATION_MESSAGE, presenter.failMessage);
        assertNull(dao.savedTruck);
    }

    @Test
    void failsWhenCoordinateIsNotANumber() {
        interactor.execute(new UpdateTruckLocationInputData(OWNER, Double.NaN, -79.3957));

        assertEquals(UpdateTruckLocationInteractor.INVALID_LOCATION_MESSAGE, presenter.failMessage);
    }

    @Test
    void failsWhenSaveThrows() {
        dao.failOnSave = true;

        interactor.execute(new UpdateTruckLocationInputData(OWNER, 43.6629, -79.3957));

        assertEquals(UpdateTruckLocationInteractor.SAVE_FAILED_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
    }

    @Test
    void failsWhenLoadThrows() {
        dao.failOnLoad = true;

        interactor.execute(new UpdateTruckLocationInputData(OWNER, 43.6629, -79.3957));

        assertEquals(UpdateTruckLocationInteractor.SAVE_FAILED_MESSAGE, presenter.failMessage);
    }

    /**
     * A fake DAO that holds one owner's truck and records what was saved.
     */
    private static class FakeDataAccessObject implements UpdateTruckLocationDataAccessInterface {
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
    private static class FakePresenter implements UpdateTruckLocationOutputBoundary {
        private UpdateTruckLocationOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(UpdateTruckLocationOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}
