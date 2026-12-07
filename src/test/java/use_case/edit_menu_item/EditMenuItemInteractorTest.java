package use_case.edit_menu_item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.SaveFailure;

class EditMenuItemInteractorTest {

    private static final String OWNER = "owner";

    private FakeDataAccessObject dao;
    private FakePresenter presenter;
    private EditMenuItemInteractor interactor;
    private FoodTruck truck;

    @BeforeEach
    void setUp() {
        truck = new FoodTruck("Test Truck", new Location(0.0, 0.0),
                List.of("Korean"), List.of());
        truck.addMenuItem(new MenuItem("Bibimbap", "Rice bowl", new BigDecimal("12.00")));
        truck.addMenuItem(new MenuItem("Tteokbokki", "Rice cakes", new BigDecimal("9.00")));
        dao = new FakeDataAccessObject(OWNER, truck);
        presenter = new FakePresenter();
        interactor = new EditMenuItemInteractor(dao, presenter);
    }

    @Test
    void editsItemSavesTruckAndShowsSuccess() {
        interactor.execute(new EditMenuItemInputData(
                OWNER, "Tteokbokki", "Spicy Tteokbokki", "9.50", "Extra spicy"));

        MenuItem edited = truck.getMenu().get(1);
        assertEquals("Spicy Tteokbokki", edited.getName());
        assertEquals("Extra spicy", edited.getDescription());
        assertEquals(new BigDecimal("9.50"), edited.getPrice());
        assertEquals(2, truck.getMenu().size());
        assertSame(truck, dao.savedTruck);

        assertNull(presenter.failMessage);
        assertEquals("Tteokbokki", presenter.successData.getOriginalName());
        assertEquals("Spicy Tteokbokki", presenter.successData.getNewName());
        assertEquals("Extra spicy", presenter.successData.getDescription());
        assertEquals(new BigDecimal("9.50"), presenter.successData.getPrice());
    }

    @Test
    void keepsNameWhenOnlyPriceAndDescriptionChange() {
        interactor.execute(new EditMenuItemInputData(
                OWNER, "Bibimbap", "Bibimbap", "13.00", "Rice bowl with egg"));

        assertEquals("Bibimbap", truck.getMenu().getFirst().getName());
        assertEquals(new BigDecimal("13.00"), truck.getMenu().getFirst().getPrice());
        assertNull(presenter.failMessage);
    }

    @Test
    void allowsChangingOnlyCapitalization() {
        interactor.execute(new EditMenuItemInputData(
                OWNER, "Bibimbap", "BIBIMBAP", "12.00", "Rice bowl"));

        assertEquals("BIBIMBAP", truck.getMenu().getFirst().getName());
        assertNull(presenter.failMessage);
    }

    @Test
    void reportsStoredNameWhenItemFoundIgnoringCase() {
        interactor.execute(new EditMenuItemInputData(
                OWNER, "  bibimbap ", "Dolsot Bibimbap", "14.00", "Rice bowl"));

        assertEquals("Bibimbap", presenter.successData.getOriginalName());
        assertEquals("Dolsot Bibimbap", truck.getMenu().getFirst().getName());
    }

    @Test
    void clearsDescriptionWhenBlank() {
        interactor.execute(new EditMenuItemInputData(
                OWNER, "Bibimbap", "Bibimbap", "12.00", "   "));

        assertEquals("", truck.getMenu().getFirst().getDescription());
        assertEquals("", presenter.successData.getDescription());
    }

    @Test
    void failsWhenNoItemChosen() {
        interactor.execute(new EditMenuItemInputData(OWNER, "  ", "Ramen", "9.00", ""));

        assertFailedWithoutChanges("Please choose the item to edit.");
    }

    @Test
    void failsWhenUserHasNoTruck() {
        interactor.execute(new EditMenuItemInputData(
                "notAnOwner", "Bibimbap", "Ramen", "9.00", ""));

        assertFailedWithoutChanges("You must be an owner with a registered truck.");
    }

    @Test
    void failsWhenItemNotOnMenu() {
        interactor.execute(new EditMenuItemInputData(OWNER, "Ramen", "Ramen", "9.00", ""));

        assertFailedWithoutChanges("\"Ramen\" is not on your menu.");
    }

    @Test
    void failsWhenNewNameTakenByAnotherItem() {
        interactor.execute(new EditMenuItemInputData(
                OWNER, "Tteokbokki", "bibimbap", "9.00", ""));

        assertFailedWithoutChanges("An item named \"bibimbap\" already exists.");
    }

    @Test
    void failsWhenPriceIsNotANumber() {
        interactor.execute(new EditMenuItemInputData(
                OWNER, "Bibimbap", "Bibimbap", "abc", "Rice bowl"));

        assertFailedWithoutChanges("Price must be a number.");
    }

    /**
     * Checks that the interactor reported the given failure and left the
     * menu and the saved data untouched.
     *
     * @param expectedMessage the failure message the presenter should receive
     */
    private void assertFailedWithoutChanges(String expectedMessage) {
        assertEquals(expectedMessage, presenter.failMessage);
        assertNull(presenter.successData);
        assertNull(dao.savedTruck);
        assertEquals("Bibimbap", truck.getMenu().get(0).getName());
        assertEquals("Tteokbokki", truck.getMenu().get(1).getName());
        assertEquals(new BigDecimal("12.00"), truck.getMenu().get(0).getPrice());
    }

    @Test
    void failsWithMessageWhenSaveFails() {
        dao.failOnSave = true;

        interactor.execute(new EditMenuItemInputData(
                OWNER, "Tteokbokki", "Spicy Tteokbokki", "9.50", "Extra spicy"));

        assertEquals(SaveFailure.MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
        assertNull(dao.savedTruck);
    }

    /**
     * A fake DAO that holds one truck for one owner and records what was saved.
     */
    private static class FakeDataAccessObject implements EditMenuItemDataAccessInterface {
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
    private static class FakePresenter implements EditMenuItemOutputBoundary {
        private EditMenuItemOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(EditMenuItemOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}