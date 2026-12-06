package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Category;
import entities.FoodTruck;
import entities.Location;
import entities.Review;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

class DatabaseReviewDataAccessObjectTest {
    private static final String TRUCK_NAME = "Campus Tacos";
    private static final LocalDateTime POSTED = LocalDateTime.of(2026, 12, 3, 12, 0);

    @TempDir
    Path temporaryDirectory;

    private Path databasePath;
    private DataBase database;
    private DatabaseReviewDataAccessObject reviewAccess;
    private User reviewer;
    private User owner;

    @BeforeEach
    void setUp() {
        databasePath = temporaryDirectory.resolve("app_database.db");
        database = new DataBase(databasePath.toString());
        database.initialize();
        reviewer = new User("reviewer", UserType.REVIEWER);
        owner = new User("owner", UserType.OWNER);
        assertTrue(database.newUser(reviewer, "reviewer-password"));
        assertTrue(database.newUser(owner, "owner-password"));
        assertTrue(database.saveFoodTruck(new FoodTruck(TRUCK_NAME,
                new Location(43.66, -79.39), List.of("Mexican"), List.of()), owner));
        reviewAccess = new DatabaseReviewDataAccessObject(database);
    }

    @Test
    void reviewsAndPhotosPersistInTheSharedDatabase() {
        final BufferedImage photo = new BufferedImage(3, 2, BufferedImage.TYPE_INT_RGB);
        reviewAccess.saveReview(TRUCK_NAME, appReview("Great tacos", 4, List.of(photo)));

        final DataBase reopened = new DataBase(databasePath.toString());
        reopened.initialize();
        final List<Review> saved = new DatabaseReviewDataAccessObject(reopened)
                .findReviews(TRUCK_NAME);

        assertEquals(1, saved.size());
        assertEquals("Great tacos", saved.getFirst().getText());
        assertEquals(reviewer, saved.getFirst().getAuthor());
        assertEquals(4, saved.getFirst().getRating(Category.OVERALL));
        assertEquals(1, saved.getFirst().getPhotos().size());
        assertEquals(3, saved.getFirst().getPhotos().getFirst().getWidth(null));
    }

    @Test
    void updatingReviewReplacesItsTextRatingsAndPhotos() {
        reviewAccess.saveReview(TRUCK_NAME, appReview("Before", 3,
                List.of(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB))));
        reviewAccess.updateReview(TRUCK_NAME, appReview("After", 5, List.of()));

        final Review saved = reviewAccess.findReviews(TRUCK_NAME).getFirst();
        assertEquals("After", saved.getText());
        assertEquals(5, saved.getRating(Category.OVERALL));
        assertTrue(saved.getPhotos().isEmpty());
    }

    @Test
    void importedReviewsFromTheSharedTruckStoreAreVisible() {
        final Review imported = Review.fromGoogleMaps("Maps reviewer",
                Map.of(Category.OVERALL, 5), "Worth the stop", List.of(), POSTED);
        final FoodTruck truck = new FoodTruck(TRUCK_NAME,
                new Location(43.66, -79.39), List.of("Mexican"), List.of());
        truck.addReview(imported);
        assertTrue(database.saveFoodTruck(truck, owner));

        final Review loaded = reviewAccess.findReviews(TRUCK_NAME).getFirst();
        assertTrue(loaded.isImported());
        assertEquals("Maps reviewer", loaded.getAuthorName());
        assertFalse(loaded.getRatings().containsKey(Category.SERVICE));
    }

    private Review appReview(String text, int overall, List<Image> photos) {
        return Review.fromInApp(reviewer, Map.of(
                Category.OVERALL, overall,
                Category.SERVICE, 4,
                Category.FOOD_QUALITY, 4,
                Category.VALUE_FOR_MONEY, 4), text, photos, POSTED);
    }
}
