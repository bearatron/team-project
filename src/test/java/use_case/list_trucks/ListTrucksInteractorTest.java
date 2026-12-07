package use_case.list_trucks;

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
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class ListTrucksInteractorTest {

    private final FakePresenter presenter = new FakePresenter();

    private static FoodTruck truck(String name, List<String> cuisines) {
        return new FoodTruck(name, new Location(43.66, -79.39), cuisines, List.of());
    }

    private static Review review(String author, int score) {
        final Map<Category, Integer> ratings = Map.of(Category.OVERALL, score,
                Category.SERVICE, score, Category.FOOD_QUALITY, score,
                Category.VALUE_FOR_MONEY, score);
        return Review.fromInApp(new User(author, UserType.REVIEWER), ratings, null, null,
                LocalDateTime.of(2026, 11, 1, 12, 0));
    }

    private void run(List<FoodTruck> trucks) {
        new ListTrucksInteractor(() -> trucks, presenter).execute();
    }

    @Test
    void summarizesEachTruck() {
        final FoodTruck truck = truck("Blue Truck", List.of("Canadian", "Burgers"));
        truck.addMenuItem(new MenuItem("Poutine", "Fries and gravy", new BigDecimal("9.50")));
        truck.addMenuItem(new MenuItem("Burger", "", new BigDecimal("12.00")));
        truck.addReview(review("alice", 5));
        truck.addReview(review("bob", 4));

        run(List.of(truck));

        assertNull(presenter.failMessage);
        assertEquals(List.of(new TruckSummary("Blue Truck", List.of("Canadian", "Burgers"),
                        new BigDecimal("9.50"), new BigDecimal("12.00"), 4.5, 2)),
                presenter.successData.getTrucks());
    }

    @Test
    void truckWithoutMenuOrReviewsHasNoPricesOrRating() {
        run(List.of(truck("New Truck", List.of("Thai"))));

        final TruckSummary summary = presenter.successData.getTrucks().get(0);
        assertNull(summary.minPrice());
        assertNull(summary.maxPrice());
        assertNull(summary.overallAverage());
        assertEquals(0, summary.reviewCount());
    }

    @Test
    void trucksAreSortedByNameIgnoringCase() {
        run(List.of(truck("pita Express", List.of()), truck("Ali's Wrap", List.of()),
                truck("Furusato", List.of())));

        final List<String> names = presenter.successData.getTrucks().stream()
                .map(TruckSummary::name)
                .toList();
        assertEquals(List.of("Ali's Wrap", "Furusato", "pita Express"), names);
    }

    @Test
    void trucksWithoutALocationAreLeftOut() {
        final FoodTruck noLocation = new FoodTruck("Nowhere", null, List.of(), List.of());

        run(List.of(noLocation, truck("Somewhere", List.of())));

        assertEquals(1, presenter.successData.getTrucks().size());
        assertEquals("Somewhere", presenter.successData.getTrucks().get(0).name());
    }

    @Test
    void noTrucksIsAnEmptyList() {
        run(List.of());

        assertNull(presenter.failMessage);
        assertTrue(presenter.successData.getTrucks().isEmpty());
    }

    @Test
    void storageFailureShowsAnError() {
        new ListTrucksInteractor(() -> {
            throw new RuntimeException("Database access failed.");
        }, presenter).execute();

        assertEquals(ListTrucksInteractor.LOAD_FAILED_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
    }

    @Test
    void summaryCopiesTheCuisines() {
        final List<String> cuisines = new ArrayList<>(List.of("Korean"));
        final TruckSummary summary = new TruckSummary("Truck", cuisines, null, null, null, 0);

        cuisines.add("Mexican");

        assertEquals(List.of("Korean"), summary.cuisines());
    }

    /**
     * A fake presenter that records what it was given.
     */
    private static class FakePresenter implements ListTrucksOutputBoundary {
        private ListTrucksOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(ListTrucksOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}
