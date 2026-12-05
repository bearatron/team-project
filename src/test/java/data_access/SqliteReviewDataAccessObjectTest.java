package data_access;

import entities.Category;
import entities.Review;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqliteReviewDataAccessObjectTest {
    @TempDir
    private Path temporaryDirectory;

    @Test
    void reviewRatingsAndPhotosSurviveReopeningTheDatabase() {
        final Path databasePath = temporaryDirectory.resolve("reviews.sqlite");
        final SqliteReviewDataAccessObject firstStore =
                new SqliteReviewDataAccessObject(databasePath);
        final User reviewer = new User("reviewer", UserType.REVIEWER);
        final LocalDateTime posted = LocalDateTime.of(2026, 12, 4, 18, 30);
        final BufferedImage photo = new BufferedImage(12, 10, BufferedImage.TYPE_INT_RGB);
        photo.setRGB(0, 0, Color.ORANGE.getRGB());
        final Review review = Review.fromInApp(reviewer, ratings(4, 5, 4, 3),
                "Great lunch", List.of(photo), posted);

        firstStore.saveReview("Campus Tacos", review);

        final Review reopened = new SqliteReviewDataAccessObject(databasePath)
                .findReviews("Campus Tacos").getFirst();
        assertEquals("reviewer", reopened.getAuthorName());
        assertEquals("Great lunch", reopened.getText());
        assertEquals(5, reopened.getRating(Category.SERVICE));
        assertEquals(posted, reopened.getTimePosted());
        assertEquals(1, reopened.getPhotos().size());
        assertEquals(12, reopened.getPhotos().getFirst().getWidth(null));
        assertEquals(Color.ORANGE.getRGB(),
                ((BufferedImage) reopened.getPhotos().getFirst()).getRGB(0, 0));
    }

    @Test
    void updatingReviewReplacesRatingsPhotosAndTextWithoutAddingAnotherReview() {
        final Path databasePath = temporaryDirectory.resolve("edit.sqlite");
        final SqliteReviewDataAccessObject store =
                new SqliteReviewDataAccessObject(databasePath);
        final User reviewer = new User("reviewer", UserType.REVIEWER);
        final LocalDateTime posted = LocalDateTime.of(2026, 12, 4, 18, 30);
        final Review original = Review.fromInApp(reviewer, ratings(4, 4, 4, 4),
                "First version", List.of(), posted);
        store.saveReview("Campus Tacos", original);

        final BufferedImage photo = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
        final Review edited = Review.fromInApp(reviewer, ratings(5, 3, 5, 4),
                "Updated version", List.of(photo), posted);
        store.updateReview("Campus Tacos", edited);

        final List<Review> reviews = new SqliteReviewDataAccessObject(databasePath)
                .findReviews("Campus Tacos");
        assertEquals(1, reviews.size());
        assertEquals("Updated version", reviews.getFirst().getText());
        assertEquals(5, reviews.getFirst().getRating(Category.OVERALL));
        assertEquals(1, reviews.getFirst().getPhotos().size());
    }

    @Test
    void updateOfMissingReviewFailsWithoutAddingIt() {
        final SqliteReviewDataAccessObject store = new SqliteReviewDataAccessObject(
                temporaryDirectory.resolve("missing.sqlite"));
        final Review review = Review.fromInApp(new User("reviewer", UserType.REVIEWER),
                ratings(4, 4, 4, 4), null, List.of(), LocalDateTime.now());

        assertThrows(IllegalStateException.class,
                () -> store.updateReview("Campus Tacos", review));
        assertNotNull(store.findReviews("Campus Tacos"));
        assertEquals(0, store.findReviews("Campus Tacos").size());
    }

    @Test
    void priorPropertiesReviewsMigrateIntoSqliteOnlyOnce() {
        final FileReviewDataAccessObject legacy = new FileReviewDataAccessObject(
                temporaryDirectory.resolve("reviews.properties"));
        final Review previousReview = Review.fromInApp(
                new User("reviewer", UserType.REVIEWER), ratings(4, 3, 5, 4),
                "Saved before the database update", List.of(),
                LocalDateTime.of(2026, 12, 3, 12, 0));
        legacy.saveReview("Campus Tacos", previousReview);
        final SqliteReviewDataAccessObject database = new SqliteReviewDataAccessObject(
                temporaryDirectory.resolve("migration.sqlite"));

        database.importLegacyReviews(legacy.findAllReviews());
        database.importLegacyReviews(legacy.findAllReviews());

        final List<Review> migrated = database.findReviews("Campus Tacos");
        assertEquals(1, migrated.size());
        assertEquals(previousReview.getText(), migrated.getFirst().getText());
        assertEquals(previousReview.getRatings(), migrated.getFirst().getRatings());
    }

    private static Map<Category, Integer> ratings(int overall, int service, int food, int value) {
        return Map.of(Category.OVERALL, overall, Category.SERVICE, service,
                Category.FOOD_QUALITY, food, Category.VALUE_FOR_MONEY, value);
    }
}
