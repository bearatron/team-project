package use_case.view_truck_details;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Category;
import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import entities.Review;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.CategoryRating;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

class ViewTruckDetailsInteractorTest {

    private FoodTruck truck;
    private FakePresenter presenter;
    private ViewTruckDetailsInteractor interactor;

    @BeforeEach
    void setUp() {
        truck = new FoodTruck("Blue Truck", new Location(43.66, -79.39),
                List.of("Canadian", "Burgers"), List.of());
        presenter = new FakePresenter();
        interactor = new ViewTruckDetailsInteractor(
                name -> name.equalsIgnoreCase(truck.getName()) ? truck : null, presenter);
    }

    @Test
    void successReturnsNameAndCuisines() {
        interactor.execute(new ViewTruckDetailsInputData("Blue Truck"));

        assertNull(presenter.failMessage);
        assertEquals("Blue Truck", presenter.successData.getName());
        assertEquals(List.of("Canadian", "Burgers"), presenter.successData.getCuisines());
    }

    @Test
    void successReturnsMenuInOrderWithPriceRange() {
        truck.addMenuItem(new MenuItem("Poutine", "Fries and gravy", new BigDecimal("9.50")));
        truck.addMenuItem(new MenuItem("Burger", "", new BigDecimal("12.00")));

        interactor.execute(new ViewTruckDetailsInputData("Blue Truck"));

        assertEquals(List.of(
                        new TruckMenuItem("Poutine", "Fries and gravy", new BigDecimal("9.50")),
                        new TruckMenuItem("Burger", "", new BigDecimal("12.00"))),
                presenter.successData.getMenu());
        assertEquals(new BigDecimal("9.50"), presenter.successData.getMinPrice());
        assertEquals(new BigDecimal("12.00"), presenter.successData.getMaxPrice());
    }

    @Test
    void emptyMenuHasNoPriceRange() {
        interactor.execute(new ViewTruckDetailsInputData("Blue Truck"));

        assertTrue(presenter.successData.getMenu().isEmpty());
        assertNull(presenter.successData.getMinPrice());
        assertNull(presenter.successData.getMaxPrice());
    }

    @Test
    void successReturnsRatingsInEveryCategory() {
        truck.addReview(Review.fromInApp(new User("alice", UserType.REVIEWER),
                Map.of(Category.OVERALL, 4, Category.SERVICE, 5,
                        Category.FOOD_QUALITY, 3, Category.VALUE_FOR_MONEY, 4),
                "Good", null, LocalDateTime.of(2026, 11, 1, 12, 0)));

        interactor.execute(new ViewTruckDetailsInputData("Blue Truck"));

        assertEquals(new CategoryRating("OVERALL", 4.0, 1), presenter.successData.getOverallRating());
        assertEquals(List.of(
                        new CategoryRating("OVERALL", 4.0, 1),
                        new CategoryRating("SERVICE", 5.0, 1),
                        new CategoryRating("FOOD_QUALITY", 3.0, 1),
                        new CategoryRating("VALUE_FOR_MONEY", 4.0, 1)),
                presenter.successData.getRatings());
    }

    @Test
    void noReviewsHaveNoOverallAverage() {
        interactor.execute(new ViewTruckDetailsInputData("Blue Truck"));

        assertEquals(new CategoryRating("OVERALL", null, 0), presenter.successData.getOverallRating());
    }

    @Test
    void failsWhenTruckDoesNotExist() {
        interactor.execute(new ViewTruckDetailsInputData("Ghost Truck"));

        assertEquals(ViewTruckDetailsInteractor.NOT_FOUND_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
    }

    @Test
    void failsWhenStorageFails() {
        interactor = new ViewTruckDetailsInteractor(name -> {
            throw new RuntimeException("Database access failed.");
        }, presenter);

        interactor.execute(new ViewTruckDetailsInputData("Blue Truck"));

        assertEquals(ViewTruckDetailsInteractor.LOAD_FAILED_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
    }

    /**
     * A fake presenter that records what it was given.
     */
    private static class FakePresenter implements ViewTruckDetailsOutputBoundary {
        private ViewTruckDetailsOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(ViewTruckDetailsOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}
