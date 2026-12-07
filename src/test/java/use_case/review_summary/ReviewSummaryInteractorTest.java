package use_case.review_summary;

import entities.Category;
import entities.FoodTruck;
import entities.Review;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReviewSummaryInteractorTest {
    private static final String TRUCK_NAME = "Test Truck";
    private static final LocalDateTime POSTED = LocalDateTime.of(2026, 11, 1, 12, 0);

    private static Review review(String text) {
        return Review.fromGoogleMaps("Reviewer", Map.of(Category.OVERALL, 4), text, null, POSTED);
    }

    private static FoodTruck truckWith(Review... reviews) {
        final FoodTruck truck = new FoodTruck(TRUCK_NAME, null, List.of("Mexican"), new ArrayList<>());
        for (Review review : reviews) {
            truck.addReview(review);
        }
        return truck;
    }

    private static class MockDataAccess implements ReviewSummaryDataAccessInterface {
        private final Map<String, FoodTruck> trucks = new HashMap<>();

        void add(FoodTruck truck) {
            trucks.put(truck.getName(), truck);
        }

        @Override
        public FoodTruck getTruck(String name) {
            return trucks.get(name);
        }
    }

    /** Returns a fixed summary and records the reviews it was given. */
    private static class MockSummarizer implements ReviewSummarizerDataAccessInterface {
        private final String summary;
        private List<String> received;

        MockSummarizer(String summary) {
            this.summary = summary;
        }

        @Override
        public String summarizeReviews(List<String> reviews) {
            received = new ArrayList<>(reviews);
            return summary;
        }
    }

    private static class MockPresenter implements ReviewSummaryOutBoundary {
        private ReviewSummaryOutputData success;
        private String failTruck;
        private String error;

        @Override
        public void prepareSuccessView(ReviewSummaryOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String truckName, String errorMessage) {
            failTruck = truckName;
            error = errorMessage;
        }
    }

    private static MockPresenter run(MockDataAccess dataAccess, MockSummarizer summarizer,
                                     String truckName) {
        final MockPresenter presenter = new MockPresenter();
        new ReviewSummaryInteractor(dataAccess, summarizer, presenter)
                .execute(new ReviewSummaryInputData(truckName));
        return presenter;
    }

    @Test
    void missingTruckFails() {
        final MockSummarizer summarizer = new MockSummarizer("Unused.");
        final MockPresenter presenter = run(new MockDataAccess(), summarizer, "Nowhere");

        assertNull(presenter.success);
        assertEquals("Nowhere", presenter.failTruck);
        assertEquals(ReviewSummaryInteractor.TRUCK_NOT_FOUND, presenter.error);
        assertNull(summarizer.received);
    }

    @Test
    void truckWithoutReviewsFails() {
        final MockDataAccess dataAccess = new MockDataAccess();
        dataAccess.add(truckWith());
        final MockSummarizer summarizer = new MockSummarizer("Unused.");

        final MockPresenter presenter = run(dataAccess, summarizer, TRUCK_NAME);

        assertNull(presenter.success);
        assertEquals(TRUCK_NAME, presenter.failTruck);
        assertEquals(ReviewSummaryInteractor.NO_REVIEWS, presenter.error);
        assertNull(summarizer.received);
    }

    @Test
    void ratingOnlyReviewsFailWithoutCallingSummarizer() {
        final MockDataAccess dataAccess = new MockDataAccess();
        dataAccess.add(truckWith(review(null), review(""), review("   ")));
        final MockSummarizer summarizer = new MockSummarizer("Unused.");

        final MockPresenter presenter = run(dataAccess, summarizer, TRUCK_NAME);

        assertNull(presenter.success);
        assertEquals(ReviewSummaryInteractor.NO_WRITTEN_REVIEWS, presenter.error);
        assertNull(summarizer.received);
    }

    @Test
    void summarizerFailureFails() {
        final MockDataAccess dataAccess = new MockDataAccess();
        dataAccess.add(truckWith(review("Great tacos")));

        final MockPresenter presenter = run(dataAccess, new MockSummarizer(null), TRUCK_NAME);

        assertNull(presenter.success);
        assertEquals(TRUCK_NAME, presenter.failTruck);
        assertEquals(ReviewSummaryInteractor.SUMMARY_FAILED, presenter.error);
    }

    @Test
    void blankSummaryFails() {
        final MockDataAccess dataAccess = new MockDataAccess();
        dataAccess.add(truckWith(review("Great tacos")));

        final MockPresenter presenter = run(dataAccess, new MockSummarizer("  "), TRUCK_NAME);

        assertNull(presenter.success);
        assertEquals(ReviewSummaryInteractor.SUMMARY_FAILED, presenter.error);
    }

    @Test
    void summarizesOnlyWrittenReviews() {
        final MockDataAccess dataAccess = new MockDataAccess();
        dataAccess.add(truckWith(review("Great tacos"), review(null), review(" "),
                review("  Long line at noon ")));
        final MockSummarizer summarizer = new MockSummarizer(" Tasty but busy. ");

        final MockPresenter presenter = run(dataAccess, summarizer, TRUCK_NAME);

        assertNull(presenter.error);
        assertEquals(TRUCK_NAME, presenter.success.getTruckName());
        assertEquals("Tasty but busy.", presenter.success.getSummary());
        assertEquals(2, summarizer.received.size());
        assertEquals(true, summarizer.received.contains("Great tacos"));
        assertEquals(true, summarizer.received.contains("Long line at noon"));
    }

    @Test
    void constructorRejectsNull() {
        final MockDataAccess dataAccess = new MockDataAccess();
        final MockSummarizer summarizer = new MockSummarizer("Unused.");
        final MockPresenter presenter = new MockPresenter();

        assertThrows(NullPointerException.class,
                () -> new ReviewSummaryInteractor(null, summarizer, presenter));
        assertThrows(NullPointerException.class,
                () -> new ReviewSummaryInteractor(dataAccess, null, presenter));
        assertThrows(NullPointerException.class,
                () -> new ReviewSummaryInteractor(dataAccess, summarizer, null));
    }
}
