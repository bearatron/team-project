package use_case;

import entities.Category;
import entities.FoodTruck;
import entities.Review;
import org.junit.jupiter.api.Test;
import use_case.sort_reviews.*;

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

    private static Review rated(Category category, int score, LocalDateTime time) {
        Map<Category, Integer> ratings = new HashMap<>();
        ratings.put(Category.OVERALL, 3);
        ratings.put(category, score);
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
        void add(String truckId, FoodTruck truck) {
            trucks.put(truckId, truck);
        }

        @Override
        public FoodTruck findById(String truckId) {
            FoodTruck truck = trucks.get(truckId);
            if (truck == null) {
                throw new TruckNotFoundException(truckId);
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

    private static RecordingPresenter run(FoodTruck truck, Category category, SortDirection direction) {
        MockDataAccess data = new MockDataAccess();
        data.add("t1", truck);
        RecordingPresenter presenter = new RecordingPresenter();
        new SortReviewsInteractor(data, presenter).execute(new SortReviewsInputData("t1", category, direction));
        return presenter;
    }

    @Test
    void highestFirstOrdersDescending() {
        Review two = rated(OTHER, 2, JAN);
        Review five = rated(OTHER, 5, JAN);
        Review three = rated(OTHER, 3, JAN);

        RecordingPresenter presenter = run(truckWith(two, five, three), OTHER, SortDirection.HIGHEST_FIRST);

        assertNull(presenter.error);
        assertEquals(List.of(five, three, two), presenter.output.getReviews());
    }

    @Test
    void outputRecordsCategorySorting() {
        RecordingPresenter presenter = run(truckWith(rated(OTHER, 4, JAN)), OTHER, SortDirection.HIGHEST_FIRST);
        assertEquals(OTHER, presenter.output.getCategory());
    }

    @Test
    void unratedReviewsComeLast() {
        Review newerUnrated = unrated(JUN);
        Review olderRated = rated(OTHER, 1, JAN);

        RecordingPresenter presenter = run(truckWith(newerUnrated, olderRated), OTHER, SortDirection.HIGHEST_FIRST);
        assertEquals(List.of(olderRated, newerUnrated), presenter.output.getReviews());
    }

    @Test
    void multipleUnratedReviewsSortedByNewest() {
        Review older = unrated(JAN);
        Review newer = unrated(JUN);

        RecordingPresenter presenter = run(truckWith(older, newer), OTHER, SortDirection.HIGHEST_FIRST);
        assertEquals(List.of(newer, older), presenter.output.getReviews());
    }

    @Test
    void tiesBrokenByNewestFirst() {
        Review older = rated(OTHER, 4, JAN);
        Review middle = rated(OTHER, 4, MAR);
        Review newer = rated(OTHER, 4, JUN);

        FoodTruck truck = truckWith(older, newer, middle);

        assertEquals(List.of(newer, middle, older),
                run(truck, OTHER, SortDirection.HIGHEST_FIRST).output.getReviews());
        assertEquals(List.of(newer, middle, older),
                run(truck, OTHER, SortDirection.LOWEST_FIRST).output.getReviews());
    }

    @Test
    void truckWithNoReviewsGivesEmptyList() {
        RecordingPresenter presenter = run(truckWith(), OTHER, SortDirection.HIGHEST_FIRST);

        assertNull(presenter.error);
        assertTrue(presenter.output.getReviews().isEmpty());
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
    void blankTruckIdCallsFailView() {
        RecordingPresenter presenter = new RecordingPresenter();
        SortReviewsInteractor interactor = new SortReviewsInteractor(new MockDataAccess(), presenter);

        interactor.execute(new SortReviewsInputData("  ", OTHER, SortDirection.HIGHEST_FIRST));
        assertNotNull(presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void missingCategoryOrDirectionCallsFailView() {
        MockDataAccess data = new MockDataAccess();
        data.add("t1", truckWith());

        RecordingPresenter noCategory = new RecordingPresenter();
        new SortReviewsInteractor(data, noCategory)
                .execute(new SortReviewsInputData("t1", null, SortDirection.HIGHEST_FIRST));
        assertNotNull(noCategory.error);
        assertNull(noCategory.output);

        RecordingPresenter noDirection = new RecordingPresenter();
        new SortReviewsInteractor(data, noDirection)
                .execute(new SortReviewsInputData("t1", OTHER, null));
        assertNotNull(noDirection.error);
        assertNull(noDirection.output);
    }
}
