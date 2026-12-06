package use_case.view_owner_cuisine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

class ViewOwnerCuisineInteractorTest {

    private static final String OWNER = "owner";

    private FakeDataAccessObject dao;
    private FakePresenter presenter;
    private ViewOwnerCuisineInteractor interactor;
    private FoodTruck truck;

    @BeforeEach
    void setUp() {
        truck = new FoodTruck("Test Truck", new Location(0.0, 0.0),
                List.of("Korean", "Mexican"), List.of());
        truck.addMenuItem(new MenuItem("Bibimbap", "Rice bowl", new BigDecimal("12.00")));
        truck.addMenuItem(new MenuItem("Tteokbokki", "Rice cakes", new BigDecimal("9.00")));
        dao = new FakeDataAccessObject(OWNER, truck);
        presenter = new FakePresenter();
        interactor = new ViewOwnerCuisineInteractor(dao, presenter);
    }

    @Test
    void successReturnsCurrentCuisinesInOrder() {
        interactor.execute(new ViewOwnerCuisineInputData(OWNER));

        assertNull(presenter.failMessage);
        assertEquals(List.of("Korean", "Mexican"), presenter.successData.getCuisines());
    }

    @Test
    void successReturnsPriceRangeFromMenu() {
        interactor.execute(new ViewOwnerCuisineInputData(OWNER));

        assertEquals(new BigDecimal("9.00"), presenter.successData.getMinPrice());
        assertEquals(new BigDecimal("12.00"), presenter.successData.getMaxPrice());
    }

    @Test
    void successWithEmptyMenuHasNoPriceRange() {
        FoodTruck emptyTruck = new FoodTruck("Empty Truck", new Location(0.0, 0.0),
                List.of("Thai"), List.of());
        dao = new FakeDataAccessObject(OWNER, emptyTruck);
        interactor = new ViewOwnerCuisineInteractor(dao, presenter);

        interactor.execute(new ViewOwnerCuisineInputData(OWNER));

        assertEquals(List.of("Thai"), presenter.successData.getCuisines());
        assertNull(presenter.successData.getMinPrice());
        assertNull(presenter.successData.getMaxPrice());
    }

    @Test
    void failsWhenUserHasNoTruck() {
        interactor.execute(new ViewOwnerCuisineInputData("not-an-owner"));

        assertEquals("You must be an owner with a registered truck.", presenter.failMessage);
        assertNull(presenter.successData);
    }

    /**
     * A fake data access object that holds one owner's truck in memory.
     */
    private static class FakeDataAccessObject implements ViewOwnerCuisineDataAccessInterface {
        private final String owner;
        private final FoodTruck truck;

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
    }

    /**
     * A fake presenter that records what the interactor sent it.
     */
    private static class FakePresenter implements ViewOwnerCuisineOutputBoundary {
        private ViewOwnerCuisineOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(ViewOwnerCuisineOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}
