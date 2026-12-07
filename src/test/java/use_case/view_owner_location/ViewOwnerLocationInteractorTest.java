package use_case.view_owner_location;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import entities.FoodTruck;
import entities.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

class ViewOwnerLocationInteractorTest {

    private static final String OWNER = "owner";
    private static final double DELTA = 1e-9;

    private FakeDataAccessObject dao;
    private FakePresenter presenter;
    private ViewOwnerLocationInteractor interactor;

    @BeforeEach
    void setUp() {
        final FoodTruck truck = new FoodTruck("Test Truck", new Location(43.66, -79.39),
                List.of("Korean"), List.of());
        dao = new FakeDataAccessObject(OWNER, truck);
        presenter = new FakePresenter();
        interactor = new ViewOwnerLocationInteractor(dao, presenter);
    }

    @Test
    void successReturnsTruckNameAndLocation() {
        interactor.execute(new ViewOwnerLocationInputData(OWNER));

        assertNull(presenter.failMessage);
        assertEquals("Test Truck", presenter.successData.getTruckName());
        assertEquals(43.66, presenter.successData.getLatitude(), DELTA);
        assertEquals(-79.39, presenter.successData.getLongitude(), DELTA);
    }

    @Test
    void failsWhenUserHasNoTruck() {
        interactor.execute(new ViewOwnerLocationInputData("someone else"));

        assertEquals(ViewOwnerLocationInteractor.NO_TRUCK_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
    }

    @Test
    void failsWhenTruckHasNoLocation() {
        dao = new FakeDataAccessObject(OWNER,
                new FoodTruck("No Location", null, List.of("Korean"), List.of()));
        interactor = new ViewOwnerLocationInteractor(dao, presenter);

        interactor.execute(new ViewOwnerLocationInputData(OWNER));

        assertEquals(ViewOwnerLocationInteractor.NO_TRUCK_MESSAGE, presenter.failMessage);
    }

    @Test
    void failsWhenLoadThrows() {
        dao.failOnLoad = true;

        interactor.execute(new ViewOwnerLocationInputData(OWNER));

        assertEquals(ViewOwnerLocationInteractor.LOAD_FAILED_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
    }

    /**
     * A fake DAO that holds one owner's truck.
     */
    private static class FakeDataAccessObject implements ViewOwnerLocationDataAccessInterface {
        private final String owner;
        private final FoodTruck truck;
        private boolean failOnLoad;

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
    }

    /**
     * A fake presenter that records what the interactor sent it.
     */
    private static class FakePresenter implements ViewOwnerLocationOutputBoundary {
        private ViewOwnerLocationOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(ViewOwnerLocationOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}
