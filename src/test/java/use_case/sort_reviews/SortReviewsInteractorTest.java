package use_case.sort_reviews;

import entities.Category;
import entities.FoodTruck;
import entities.Review;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SortReviewsInteractorTest {
    private static final LocalDateTime JAN = LocalDateTime.of(2026, 1, 1, 12, 0);
    private static final LocalDateTime MAR = LocalDateTime.of(2026, 3, 1, 12, 0);
    private static final LocalDateTime JUN = LocalDateTime.of(2026, 6, 1, 12, 0);

    private static final Category OTHER = categoryOtherThanOverall();

    private static Category categoryOtherThanOverall() {
        for (Category category : Category.values()) {
            if (category != Category.OVERALL) {
                return category;
            }
        }
        throw new IllegalStateException("Category needs a value that is not OVERALL for these tests");
    }

    private static Review rated(int score, LocalDateTime time) {
        Map<Category, Integer> ratings = new HashMap<>();
        ratings.put(Category.OVERALL, 3);
        ratings.put(SortReviewsInteractorTest.OTHER, score);
        return Review.fromGoogleMaps("Reviewer", ratings, null, null, time);
    }

    private static Review unrated(LocalDateTime time) {
        return Review.fromGoogleMaps("Reviewer", Map.of(Category.OVERALL, 3),
                null, null, time);
    }

    private static FoodTruck truckWith(Review... reviews) {
        FoodTruck truck = new FoodTruck("Test Truck", null, List.of("Mexican"), new ArrayList<>());
        for (Review review : reviews) {
            truck.addReview(review);
        }
        return truck;
    }
    private static class MockDataAccess implements SortReviewsDataAccessInterface {
        private final Map<String, FoodTruck> trucks = new HashMap<>();

        void add(FoodTruck truck) {
            trucks.put(truck.getName(), truck);
        }

        @Override
        public FoodTruck findByName(String truckName) throws TruckNotFoundException {
            FoodTruck truck = trucks.get(truckName);

            if (truck == null) {
                throw new TruckNotFoundException("Food truck not found: " + truckName);
            }
            return truck;
        }
    }

    private static class RecordingPresenter implements SortReviewsOutputBoundary {
        SortReviewsOutputData output;
        String error;

        @Override
        public void prepareSuccessView(SortReviewsOutputData output) {
            this.output = output;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }

    private static RecordingPresenter run(FoodTruck truck, SortDirection direction) {
        MockDataAccess data = new MockDataAccess();
        data.add(truck);
        RecordingPresenter presenter = new RecordingPresenter();
        new SortReviewsInteractor(data, presenter).execute(new SortReviewsInputData(truck.getName(),
                SortReviewsInteractorTest.OTHER, direction));
        return presenter;
    }

    private static List<Integer> scoresOf(RecordingPresenter presenter) {
        return presenter.output.reviews().stream().map(SortedReviewData::score).toList();
    }

    private static List<LocalDateTime> timesOf(RecordingPresenter presenter) {
        return presenter.output.reviews().stream().map(SortedReviewData::timePosted).toList();
    }

    @Test
    void highestFirstOrdersDescending() {
        Review two = rated(2, JAN);
        Review five = rated(5, JAN);
        Review three = rated(3, JAN);

        RecordingPresenter presenter = run(truckWith(two, five, three), SortDirection.HIGHEST_FIRST);

        assertNull(presenter.error);
        assertEquals(List.of(5, 3, 2), scoresOf(presenter));
    }

    @Test
    void outputRecordsCategorySorting() {
        RecordingPresenter presenter = run(truckWith(rated(4, JAN)), SortDirection.HIGHEST_FIRST);
        assertEquals(OTHER, presenter.output.category());
    }

    @Test
    void unratedReviewsComeLast() {
        Review newerUnrated = unrated(JUN);
        Review olderRated = rated(1, JAN);

        RecordingPresenter presenter = run(truckWith(newerUnrated, olderRated), SortDirection.HIGHEST_FIRST);
        assertEquals(java.util.Arrays.asList(1, null), scoresOf(presenter));
    }

    @Test
    void multipleUnratedReviewsSortedByNewest() {
        Review older = unrated(JAN);
        Review newer = unrated(JUN);

        RecordingPresenter presenter = run(truckWith(older, newer), SortDirection.HIGHEST_FIRST);
        assertEquals(java.util.Arrays.asList(null, null), scoresOf(presenter));
    }

    @Test
    void tiesBrokenByNewestFirst() {
        Review older = rated(4, JAN);
        Review middle = rated(4, MAR);
        Review newer = rated(4, JUN);

        FoodTruck truck = truckWith(older, newer, middle);

        assertEquals(List.of(JUN, MAR, JAN),
                timesOf(run(truck, SortDirection.HIGHEST_FIRST)));
        assertEquals(List.of(JUN, MAR, JAN),
                timesOf(run(truck, SortDirection.LOWEST_FIRST)));
    }

    @Test
    void truckWithNoReviewsGivesEmptyList() {
        RecordingPresenter presenter = run(truckWith(), SortDirection.HIGHEST_FIRST);

        assertNull(presenter.error);
        assertTrue(presenter.output.reviews().isEmpty());
    }

    @Test
    void unknownTruckCallsFailView() {
        RecordingPresenter presenter = new RecordingPresenter();
        SortReviewsInteractor interactor = new SortReviewsInteractor(new MockDataAccess(), presenter);

        interactor.execute(new SortReviewsInputData("nope", OTHER, SortDirection.HIGHEST_FIRST));
        assertNotNull(presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void blankTruckNameCallsFailView() {
        RecordingPresenter presenter = new RecordingPresenter();
        SortReviewsInteractor interactor = new SortReviewsInteractor(new MockDataAccess(), presenter);

        interactor.execute(new SortReviewsInputData("  ", OTHER, SortDirection.HIGHEST_FIRST));
        assertNotNull(presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void missingCategoryOrDirectionCallsFailView() {
        MockDataAccess data = new MockDataAccess();
        data.add(truckWith());

        RecordingPresenter noCategory = new RecordingPresenter();
        new SortReviewsInteractor(data, noCategory)
                .execute(new SortReviewsInputData("Test Truck", null, SortDirection.HIGHEST_FIRST));
        assertNotNull(noCategory.error);
        assertNull(noCategory.output);

        RecordingPresenter noDirection = new RecordingPresenter();
        new SortReviewsInteractor(data, noDirection)
                .execute(new SortReviewsInputData("Test Truck", OTHER, null));
        assertNotNull(noDirection.error);
        assertNull(noDirection.output);
    }
}
