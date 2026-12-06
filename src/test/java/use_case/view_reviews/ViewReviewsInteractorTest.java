package use_case.view_reviews;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import entities.Category;
import entities.FoodTruck;
import entities.Location;
import entities.Reply;
import entities.Review;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ViewReviewsInteractorTest {
    private static final String TRUCK_NAME = "Food Truck 1";

    private MockDataAccess dataAccess;
    private RecordingPresenter presenter;
    private ViewReviewsInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new MockDataAccess();
        presenter = new RecordingPresenter();
        interactor = new ViewReviewsInteractor(dataAccess, presenter);
    }

    @Test
    void reviewsComeBackNewestFirst() {
        final FoodTruck truck = truckWith(
                imported("Old", "2026-11-01T12:00"),
                imported("Newest", "2026-11-28T12:00"),
                imported("Middle", "2026-11-15T12:00"));

        run(truck);

        assertEquals(List.of("Newest", "Middle", "Old"), authors());
    }

    @Test
    void eachReviewCarriesAuthorSourceTextAndTime() {
        final LocalDateTime posted = LocalDateTime.parse("2026-11-10T08:30");
        final User reviewer = new User("clelia", UserType.REVIEWER);
        final Review inApp = Review.fromInApp(reviewer, allRated(4, 3), "Tasty", null, posted);
        run(truckWith(inApp));

        final ViewedReviewData data = presenter.success.reviews().get(0);
        assertEquals("clelia", data.authorName());
        assertEquals("APP", data.source());
        assertEquals("Tasty", data.text());
        assertEquals(posted, data.timePosted());
    }

    @Test
    void importedReviewReportsGoogleMapsSource() {
        run(truckWith(imported("Joshua", "2026-11-25T12:00")));

        assertEquals("GOOGLE_MAPS", presenter.success.reviews().get(0).source());
    }

    @Test
    void categoryRatingsAreReturnedForEveryRatedCategory() {
        final Review inApp = Review.fromInApp(new User("a", UserType.REVIEWER),
                allRated(5, 2), "Text", null, LocalDateTime.parse("2026-11-10T08:30"));
        run(truckWith(inApp));

        final Map<Category, Integer> ratings = presenter.success.reviews().get(0).ratings();
        assertEquals(Category.values().length, ratings.size());
        assertEquals(Integer.valueOf(5), ratings.get(Category.OVERALL));
        assertEquals(Integer.valueOf(2), ratings.get(Category.SERVICE));
    }

    @Test
    void importedReviewOnlyHasAnOverallRating() {
        run(truckWith(imported("Joshua", "2026-11-25T12:00")));

        final Map<Category, Integer> ratings = presenter.success.reviews().get(0).ratings();
        assertEquals(Map.of(Category.OVERALL, 4), ratings);
    }

    @Test
    void imagesAreReturned() {
        final List<Image> photos = List.of(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB));
        final Review withPhoto = Review.fromGoogleMaps("Soham",
                Map.of(Category.OVERALL, 5), "Look", photos, LocalDateTime.parse("2026-11-01T12:00"));
        run(truckWith(withPhoto));

        assertEquals(1, presenter.success.reviews().get(0).photos().size());
    }

    @Test
    void reviewWithoutImagesGivesAnEmptyList() {
        run(truckWith(imported("Joshua", "2026-11-25T12:00")));

        assertTrue(presenter.success.reviews().get(0).photos().isEmpty());
    }

    @Test
    void ownerReplyIsReturnedWhenThereIsOne() {
        final Review review = imported("Joshua", "2026-11-25T12:00");
        final LocalDateTime replied = LocalDateTime.parse("2026-11-26T09:00");
        review.setReply(new Reply("Thanks!", replied));
        run(truckWith(review));

        final ViewedReviewData data = presenter.success.reviews().get(0);
        assertEquals("Thanks!", data.replyText());
        assertEquals(replied, data.replyTimestamp());
    }

    @Test
    void replyIsNullWhenThereIsNone() {
        run(truckWith(imported("Joshua", "2026-11-25T12:00")));

        final ViewedReviewData data = presenter.success.reviews().get(0);
        assertNull(data.replyText());
        assertNull(data.replyTimestamp());
    }

    @Test
    void truckWithNoReviewsGivesAnEmptyListNotAnError() {
        run(truckWith());

        assertNotNull(presenter.success);
        assertTrue(presenter.success.reviews().isEmpty());
        assertNull(presenter.failure);
    }

    @Test
    void outputNamesTheTruck() {
        run(truckWith());

        assertEquals(TRUCK_NAME, presenter.success.truckName());
    }

    @Test
    void unknownTruckGivesAnError() {
        interactor.execute(new ViewReviewsInputData("Nope"));

        assertEquals("No truck named: Nope", presenter.failure);
        assertNull(presenter.success);
    }

    @Test
    void blankTruckNameGivesAnError() {
        interactor.execute(new ViewReviewsInputData("   "));

        assertNotNull(presenter.failure);
        assertNull(presenter.success);
    }

    @Test
    void missingTruckNameGivesAnError() {
        interactor.execute(new ViewReviewsInputData(null));

        assertNotNull(presenter.failure);
        assertNull(presenter.success);
    }

    @Test
    void theTrucksOwnReviewListIsNotReordered() {
        final Review first = imported("Old", "2026-11-01T12:00");
        final Review second = imported("New", "2026-11-28T12:00");
        final FoodTruck truck = truckWith(first, second);

        run(truck);

        assertSame(first, truck.getReviews().get(0));
        assertSame(second, truck.getReviews().get(1));
    }

    private void run(FoodTruck truck) {
        dataAccess.trucks.put(truck.getName(), truck);
        interactor.execute(new ViewReviewsInputData(truck.getName()));
    }

    private List<String> authors() {
        final List<String> names = new ArrayList<>();
        for (ViewedReviewData review : presenter.success.reviews()) {
            names.add(review.authorName());
        }
        return names;
    }

    private static FoodTruck truckWith(Review... reviews) {
        final FoodTruck truck = new FoodTruck(TRUCK_NAME,
                new Location(43.66, -79.39), List.of("Korean"), List.of());
        for (Review review : reviews) {
            truck.addReview(review);
        }
        return truck;
    }

    private static Review imported(String author, String posted) {
        return Review.fromGoogleMaps(author, Map.of(Category.OVERALL, 4),
                "Imported", null, LocalDateTime.parse(posted));
    }

    private static Map<Category, Integer> allRated(int overall, int other) {
        final Map<Category, Integer> ratings = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            ratings.put(category, other);
        }
        ratings.put(Category.OVERALL, overall);
        return ratings;
    }

    private static class MockDataAccess implements ViewReviewsDataAccessInterface {
        private final Map<String, FoodTruck> trucks = new HashMap<>();

        @Override
        public FoodTruck getTruckByName(String truckName) {
            return trucks.get(truckName);
        }
    }

    private static class RecordingPresenter implements ViewReviewsOutputBoundary {
        private ViewReviewsOutputData success;
        private String failure;

        @Override
        public void prepareSuccessView(ViewReviewsOutputData output) {
            success = output;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }
    }
}
