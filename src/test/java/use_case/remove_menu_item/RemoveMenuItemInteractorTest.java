package use_case.remove_menu_item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import entities.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.SaveFailure;

import entities.FoodTruck;
import entities.MenuItem;

class RemoveMenuItemInteractorTest {

    private static final String OWNER = "owner";

    private FakeDataAccessObject dao;
    private FakePresenter presenter;
    private RemoveMenuItemInteractor interactor;
    private FoodTruck truck;

    @BeforeEach
    void setUp() {
        truck = createTruck();
        truck.addMenuItem(new MenuItem("Poutine", "Fries with gravy", new BigDecimal("8.50")));
        dao = new FakeDataAccessObject(OWNER, truck);
        presenter = new FakePresenter();
        interactor = new RemoveMenuItemInteractor(dao, presenter);
    }

    @Test
    void removesItemSavesTruckAndShowsSuccess() {
        interactor.execute(new RemoveMenuItemInputData(OWNER, "Poutine"));

        assertFalse(truck.hasMenuItem("Poutine"));
        assertSame(truck, dao.savedTruck);
        assertNotNull(presenter.successData);
        assertEquals("Poutine", presenter.successData.getName());
        assertNull(presenter.failMessage);
    }

    @Test
    void trimsNameBeforeRemoving() {
        interactor.execute(new RemoveMenuItemInputData(OWNER, "  Poutine  "));

        assertFalse(truck.hasMenuItem("Poutine"));
        assertEquals("Poutine", presenter.successData.getName());
    }

    @Test
    void failsWhenNameIsBlank() {
        interactor.execute(new RemoveMenuItemInputData(OWNER, "   "));

        assertEquals("Please choose the item to remove.", presenter.failMessage);
        assertNull(presenter.successData);
        assertTrue(truck.hasMenuItem("Poutine"));
        assertNull(dao.savedTruck);
    }

    @Test
    void failsWhenUserHasNoTruck() {
        interactor.execute(new RemoveMenuItemInputData("notAnOwner", "Poutine"));

        assertEquals("You must be an owner with a registered truck.", presenter.failMessage);
        assertNull(presenter.successData);
        assertNull(dao.savedTruck);
    }

    @Test
    void failsWhenItemNotOnMenu() {
        interactor.execute(new RemoveMenuItemInputData(OWNER, "Tacos"));

        assertEquals("\"Tacos\" is not on your menu.", presenter.failMessage);
        assertNull(presenter.successData);
        assertTrue(truck.hasMenuItem("Poutine"));
        assertNull(dao.savedTruck);
    }

    @Test
    void failsWhenNameIsNull() {
        interactor.execute(new RemoveMenuItemInputData(OWNER, null));

        assertNotNull(presenter.failMessage);
        assertNull(presenter.successData);
        assertTrue(truck.hasMenuItem("Poutine"));
        assertNull(dao.savedTruck);
    }

    private static FoodTruck createTruck() {
        return new FoodTruck("Test Truck", new Location(0.0, 0.0),
                List.of("Mexican"), List.of());
    }

    @Test
    void failsWithMessageWhenSaveFails() {
        dao.failOnSave = true;

        interactor.execute(new RemoveMenuItemInputData(OWNER, "Poutine"));

        assertEquals(SaveFailure.MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
        assertNull(dao.savedTruck);
    }

    /**
     * A fake DAO that holds one truck for one owner and records what was saved.
     */
    private static class FakeDataAccessObject implements RemoveMenuItemDataAccessInterface {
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
    private static class FakePresenter implements RemoveMenuItemOutputBoundary {
        private RemoveMenuItemOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(RemoveMenuItemOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}