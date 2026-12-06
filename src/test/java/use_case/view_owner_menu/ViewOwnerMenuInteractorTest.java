package use_case.view_owner_menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ViewOwnerMenuInteractorTest {

    private static final String OWNER = "owner";

    private FoodTruck truck;
    private FakePresenter presenter;
    private ViewOwnerMenuInteractor interactor;

    @BeforeEach
    void setUp() {
        truck = new FoodTruck("Test Truck", new Location(0.0, 0.0),
                List.of("Korean"), List.of());
        presenter = new FakePresenter();
        interactor = new ViewOwnerMenuInteractor(new FakeDataAccessObject(OWNER, truck),
                presenter);
    }

    @Test
    void returnsItemsInMenuOrder() {
        truck.addMenuItem(new MenuItem("Bibimbap", "Rice bowl", new BigDecimal("12.00")));
        truck.addMenuItem(new MenuItem("Tteokbokki", "", new BigDecimal("9.00")));

        interactor.execute(new ViewOwnerMenuInputData(OWNER));

        assertNull(presenter.failMessage);
        assertEquals(List.of(
                        new MenuItemInfo("Bibimbap", "Rice bowl", new BigDecimal("12.00")),
                        new MenuItemInfo("Tteokbokki", "", new BigDecimal("9.00"))),
                presenter.successData.getItems());
    }

    @Test
    void returnsEmptyListWhenMenuIsEmpty() {
        interactor.execute(new ViewOwnerMenuInputData(OWNER));

        assertNull(presenter.failMessage);
        assertTrue(presenter.successData.getItems().isEmpty());
    }

    @Test
    void failsWhenUserHasNoTruck() {
        interactor.execute(new ViewOwnerMenuInputData("notAnOwner"));

        assertEquals("You must be an owner with a registered truck.", presenter.failMessage);
        assertNull(presenter.successData);
    }

    /**
     * A fake DAO that holds one truck for one owner.
     */
    private static class FakeDataAccessObject implements ViewOwnerMenuDataAccessInterface {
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
    private static class FakePresenter implements ViewOwnerMenuOutputBoundary {
        private ViewOwnerMenuOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(ViewOwnerMenuOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}
