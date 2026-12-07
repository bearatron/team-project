package use_case.edit_cuisine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.SaveFailure;

import java.math.BigDecimal;
import java.util.List;

class EditCuisineInteractorTest {

    private static final String OWNER = "owner";
    private static final String NO_TRUCK_MESSAGE =
            "You must be an owner with a registered truck.";
    private static final String NO_CUISINE_MESSAGE = "Enter at least one cuisine.";

    private FakeDataAccessObject dao;
    private FakePresenter presenter;
    private EditCuisineInteractor interactor;
    private FoodTruck truck;

    @BeforeEach
    void setUp() {
        truck = new FoodTruck("Test Truck", new Location(0.0, 0.0),
                List.of("Korean"), List.of());
        truck.addMenuItem(new MenuItem("Bibimbap", "Rice bowl", new BigDecimal("12.00")));
        truck.addMenuItem(new MenuItem("Tteokbokki", "Rice cakes", new BigDecimal("9.00")));
        dao = new FakeDataAccessObject(OWNER, truck);
        presenter = new FakePresenter();
        interactor = new EditCuisineInteractor(dao, presenter);
    }

    // ----- Success -----

    @Test
    void successUpdatesCuisinesAndSaves() {
        interactor.execute(new EditCuisineInputData(OWNER, "Korean, Mexican"));

        assertNull(presenter.failMessage);
        assertEquals(List.of("Korean", "Mexican"), truck.getCuisineType());
        assertSame(truck, dao.savedTruck);
        assertEquals(List.of("Korean", "Mexican"), presenter.successData.getCuisines());
    }

    @Test
    void successCleansCuisineTextBeforeSaving() {
        interactor.execute(new EditCuisineInputData(OWNER, "  mexican , Mexican,, Thai "));

        assertEquals(List.of("mexican", "Thai"), truck.getCuisineType());
        assertEquals(List.of("mexican", "Thai"), presenter.successData.getCuisines());
    }

    @Test
    void successReturnsPriceRangeFromMenu() {
        interactor.execute(new EditCuisineInputData(OWNER, "Korean"));

        assertEquals(new BigDecimal("9.00"), presenter.successData.getMinPrice());
        assertEquals(new BigDecimal("12.00"), presenter.successData.getMaxPrice());
    }

    @Test
    void successWithEmptyMenuHasNoPriceRange() {
        FoodTruck emptyTruck = new FoodTruck("Empty Truck", new Location(0.0, 0.0),
                List.of("Korean"), List.of());
        dao = new FakeDataAccessObject(OWNER, emptyTruck);
        interactor = new EditCuisineInteractor(dao, presenter);

        interactor.execute(new EditCuisineInputData(OWNER, "Thai"));

        assertEquals(List.of("Thai"), presenter.successData.getCuisines());
        assertNull(presenter.successData.getMinPrice());
        assertNull(presenter.successData.getMaxPrice());
    }

    // ----- Failure -----

    @Test
    void failsWhenUserHasNoTruck() {
        interactor.execute(new EditCuisineInputData("not-an-owner", "Thai"));

        assertEquals(NO_TRUCK_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
        assertNull(dao.savedTruck);
        assertEquals(List.of("Korean"), truck.getCuisineType());
    }

    @Test
    void failsWhenCuisineTextHasNoCuisines() {
        interactor.execute(new EditCuisineInputData(OWNER, " , ,"));

        assertEquals(NO_CUISINE_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
        assertNull(dao.savedTruck);
        assertEquals(List.of("Korean"), truck.getCuisineType());
    }

    @Test
    void failsWhenCuisineTextIsNull() {
        interactor.execute(new EditCuisineInputData(OWNER, null));

        assertEquals(NO_CUISINE_MESSAGE, presenter.failMessage);
        assertNull(dao.savedTruck);
    }

    @Test
    void reportsMissingTruckBeforeMissingCuisines() {
        interactor.execute(new EditCuisineInputData("not-an-owner", ""));

        assertEquals(NO_TRUCK_MESSAGE, presenter.failMessage);
    }

    @Test
    void failsWithMessageWhenSaveFails() {
        dao.failOnSave = true;

        interactor.execute(new EditCuisineInputData(OWNER, "Korean, Mexican"));

        assertEquals(SaveFailure.MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
        assertNull(dao.savedTruck);
    }

    /**
     * A fake data access object that holds one owner's truck in memory.
     */
    private static class FakeDataAccessObject implements EditCuisineDataAccessInterface {
        private final String owner;
        private final FoodTruck truck;
        private FoodTruck savedTruck;
        private boolean failOnSave;

        FakeDataAccessObject(String owner, FoodTruck truck) {
            this.owner = owner;
            this.truck = truck;
        }

        @Override
        public FoodTruck getTruckByOwner(String username) {
            if (owner.equals(username)) {
                return truck;
            }
            return null;
        }

        @Override
        public void save(FoodTruck truckToSave) {
            if (failOnSave) {
                throw new RuntimeException("Database access failed.");
            }
            savedTruck = truckToSave;
        }
    }

    /**
     * A fake presenter that records what the interactor sent it.
     */
    private static class FakePresenter implements EditCuisineOutputBoundary {
        private EditCuisineOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(EditCuisineOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}