package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import entities.Category;
import entities.Review;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

class RatingAggregatorTest {

    private static final LocalDateTime TIME = LocalDateTime.of(2026, 11, 1, 12, 0);

    private static Review inApp(String author, int overall, int service, int food, int value) {
        return Review.fromInApp(new User(author, UserType.REVIEWER),
                Map.of(Category.OVERALL, overall, Category.SERVICE, service,
                        Category.FOOD_QUALITY, food, Category.VALUE_FOR_MONEY, value),
                null, null, TIME);
    }

    private static Review imported(String author, Map<Category, Integer> ratings) {
        return Review.fromGoogleMaps(author, ratings, null, null, TIME);
    }

    @Test
    void noReviewsHaveNoAveragesInAnyCategory() {
        final List<CategoryRating> ratings = RatingAggregator.aggregate(List.of());

        assertEquals(Category.values().length, ratings.size());
        for (CategoryRating rating : ratings) {
            assertNull(rating.average());
            assertEquals(0, rating.count());
        }
    }

    @Test
    void ratingsAreInCategoryOrder() {
        final List<String> categories = RatingAggregator.aggregate(List.of()).stream()
                .map(CategoryRating::category)
                .toList();

        assertEquals(List.of("OVERALL", "SERVICE", "FOOD_QUALITY", "VALUE_FOR_MONEY"), categories);
    }

    @Test
    void averagesEachCategorySeparately() {
        final List<CategoryRating> ratings = RatingAggregator.aggregate(List.of(
                inApp("alice", 4, 5, 3, 2),
                inApp("bob", 2, 3, 5, 4)));

        assertEquals(new CategoryRating("OVERALL", 3.0, 2), ratings.get(0));
        assertEquals(new CategoryRating("SERVICE", 4.0, 2), ratings.get(1));
        assertEquals(new CategoryRating("FOOD_QUALITY", 4.0, 2), ratings.get(2));
        assertEquals(new CategoryRating("VALUE_FOR_MONEY", 3.0, 2), ratings.get(3));
    }

    @Test
    void averagesAreRoundedToTwoDecimalPlaces() {
        final CategoryRating overall = RatingAggregator.aggregate(List.of(
                inApp("alice", 5, 5, 5, 5),
                inApp("bob", 4, 4, 4, 4),
                inApp("carol", 4, 4, 4, 4)), Category.OVERALL);

        // 13 / 3 = 4.333...
        assertEquals(4.33, overall.average());
        assertEquals(3, overall.count());
    }

    @Test
    void importedReviewsOnlyCountTowardOverall() {
        final List<CategoryRating> ratings = RatingAggregator.aggregate(List.of(
                inApp("alice", 4, 4, 4, 4),
                imported("Google User", Map.of(Category.OVERALL, 2, Category.SERVICE, 1))));

        assertEquals(new CategoryRating("OVERALL", 3.0, 2), ratings.get(0));
        // the imported review's SERVICE score is ignored
        assertEquals(new CategoryRating("SERVICE", 4.0, 1), ratings.get(1));
    }

    @Test
    void truckWithOnlyImportedReviewsHasOnlyAnOverallAverage() {
        final List<CategoryRating> ratings = RatingAggregator.aggregate(List.of(
                imported("Google User", Map.of(Category.OVERALL, 5))));

        assertEquals(new CategoryRating("OVERALL", 5.0, 1), ratings.get(0));
        assertEquals(new CategoryRating("SERVICE", null, 0), ratings.get(1));
        assertEquals(new CategoryRating("FOOD_QUALITY", null, 0), ratings.get(2));
        assertEquals(new CategoryRating("VALUE_FOR_MONEY", null, 0), ratings.get(3));
    }
}
