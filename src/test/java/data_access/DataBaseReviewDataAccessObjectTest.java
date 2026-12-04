package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.junit.jupiter.api.io.TempDir;
import use_case.import_google_reviews.GoogleMapsReviewData;
import use_case.import_google_reviews.ImportGoogleReviewsInputData;
import use_case.import_google_reviews.ImportGoogleReviewsInteractor;
import use_case.import_google_reviews.ImportGoogleReviewsOutputBoundary;
import use_case.import_google_reviews.ImportGoogleReviewsOutputData;
import use_case.post_review.PostReviewInputData;
import use_case.post_review.PostReviewInteractor;
import use_case.post_review.PostReviewOutputBoundary;
import use_case.post_review.PostReviewOutputData;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Runs the review use cases against a real copy of the team's SQLite
 * database, then reads the truck back to check what was stored.
 */
class DataBaseReviewDataAccessObjectTest {

    private static final Path SCHEMA_PATH = Paths.get("src/test/java/data_access/schema.db");
    private static final LocalDateTime GOOGLE_DATE = LocalDateTime.of(2026, 11, 1, 9, 30);

    @TempDir
    Path tempDir;

    private DataBase database;
    private DataBaseReviewDataAccessObject reviewDataAccess;
    private final InMemoryCurrentUserDataAccessObject currentUser =
            new InMemoryCurrentUserDataAccessObject();
    private final User olivia = new User("olivia", UserType.OWNER);
    private final User alice = new User("alice", UserType.REVIEWER);
    private final User bob = new User("bob", UserType.REVIEWER);
    private String lastError;

    @BeforeEach
    void setUp() throws IOException {
        final Path databasePath = tempDir.resolve("test.db");
        Files.copy(SCHEMA_PATH, databasePath);
        database = new DataBase(databasePath.toString());
        database.newUser(olivia, "pw");
        database.newUser(alice, "pw");
        database.newUser(bob, "pw");

        final FoodTruck truck = new FoodTruck("Taco Truck", new Location(43.66, -79.39),
                List.of("Mexican"), List.of());
        truck.addMenuItem(new MenuItem("Taco", "Corn tortilla", new BigDecimal("4.50")));
        assertTrue(database.saveFoodTruck(truck, olivia));

        reviewDataAccess = new DataBaseReviewDataAccessObject(database);
    }

    private static Map<Category, Integer> allRatings(int score) {
        final Map<Category, Integer> ratings = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            ratings.put(category, score);
        }
        return ratings;
    }

    private void postAs(User user, String text) {
        currentUser.setCurrentUser(user);
        final PostReviewInteractor interactor = new PostReviewInteractor(reviewDataAccess,
                currentUser, file -> null, new PostReviewOutputBoundary() {
                    @Override
                    public void prepareSuccessView(PostReviewOutputData outputData) {
                        lastError = null;
                    }

                    @Override
                    public void prepareFailView(String errorMessage) {
                        lastError = errorMessage;
                    }
                });
        interactor.execute(new PostReviewInputData("Taco Truck", allRatings(4), text, null));
    }

    private int importAsOlivia(List<GoogleMapsReviewData> googleReviews) {
        currentUser.setCurrentUser(olivia);
        final int[] imported = new int[1];
        final ImportGoogleReviewsInteractor interactor = new ImportGoogleReviewsInteractor(
                reviewDataAccess, currentUser, listingId -> googleReviews,
                new ImportGoogleReviewsOutputBoundary() {
                    @Override
                    public void prepareSuccessView(ImportGoogleReviewsOutputData outputData) {
                        lastError = null;
                        imported[0] = outputData.getImportedCount();
                    }

                    @Override
                    public void prepareFailView(String errorMessage) {
                        lastError = errorMessage;
                    }
                });
        interactor.execute(new ImportGoogleReviewsInputData("listing-123"));
        return imported[0];
    }

    @Test
    void postedReviewIsStoredInTheDatabase() {
        postAs(alice, "Great tacos");

        assertNull(lastError);
        final FoodTruck stored = database.loadFoodTruck("Taco Truck");
        assertEquals(1, stored.getReviews().size());
        final Review review = stored.getReviews().get(0);
        assertTrue(review.isAuthoredBy(alice));
        assertEquals("Great tacos", review.getText());
        assertEquals(allRatings(4), review.getRatings());
    }

    @Test
    void savingAReviewKeepsTheOwnerAndTheMenu() {
        postAs(alice, "Great tacos");

        final FoodTruck ownersTruck = database.getTruckByOwner(olivia);
        assertNotNull(ownersTruck);
        assertEquals("Taco Truck", ownersTruck.getName());
        assertTrue(ownersTruck.hasMenuItem("Taco"));
    }

    @Test
    void reviewsFromDifferentReviewersAreAllKept() {
        postAs(alice, "Great tacos");
        postAs(bob, "Too spicy");

        assertNull(lastError);
        assertEquals(2, database.loadFoodTruck("Taco Truck").getReviews().size());
    }

    @Test
    void secondReviewBySameUserIsRejectedAfterReloading() {
        postAs(alice, "First");
        postAs(alice, "Second");

        assertEquals("You have already reviewed this truck.", lastError);
        assertEquals(1, database.loadFoodTruck("Taco Truck").getReviews().size());
    }

    @Test
    void importedReviewsAreStoredAndNotImportedTwice() {
        final List<GoogleMapsReviewData> googleReviews = List.of(
                new GoogleMapsReviewData("Sam P.", 5, "Best tacos", GOOGLE_DATE),
                new GoogleMapsReviewData("Kai L.", 3, null, GOOGLE_DATE.plusDays(1)));

        assertEquals(2, importAsOlivia(googleReviews));
        assertEquals(0, importAsOlivia(googleReviews));

        assertNull(lastError);
        final List<Review> stored = database.loadFoodTruck("Taco Truck").getReviews();
        assertEquals(2, stored.size());
        assertTrue(stored.get(0).isImported());
        assertTrue(stored.get(1).isImported());
    }

    @Test
    void savingATruckThatIsNotInTheDatabaseFails() {
        final FoodTruck unknown = new FoodTruck("Ghost Truck", new Location(0, 0), List.of(),
                List.of());

        assertThrows(IllegalStateException.class, () -> reviewDataAccess.save(unknown));
    }
}
