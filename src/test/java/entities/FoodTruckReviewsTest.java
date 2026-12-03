package entities;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Tests the review lookups on {@link FoodTruck} that the review use cases rely on.
 */
class FoodTruckReviewsTest {

    private static final LocalDateTime POSTED = LocalDateTime.of(2026, 11, 20, 12, 0);

    private final User alice = new User("alice", UserType.REVIEWER);
    private FoodTruck truck;

    @BeforeEach
    void setUp() {
        truck = new FoodTruck("Taco Truck", new Location(43.66, -79.39), List.of("Mexican"),
                List.of());
    }

    private static Map<Category, Integer> allCategories(int score) {
        final Map<Category, Integer> ratings = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            ratings.put(category, score);
        }
        return ratings;
    }

    // hasReviewBy

    @Test
    void hasReviewByIsFalseForATruckWithNoReviews() {
        assertFalse(truck.hasReviewBy(alice));
    }

    @Test
    void hasReviewByFindsTheUsersInAppReview() {
        truck.addReview(Review.fromInApp(alice, allCategories(4), null, null, POSTED));

        assertTrue(truck.hasReviewBy(new User("alice", UserType.REVIEWER)));
        assertFalse(truck.hasReviewBy(new User("bob", UserType.REVIEWER)));
    }

    @Test
    void hasReviewByIgnoresImportedReviewsWithTheSameName() {
        truck.addReview(Review.fromGoogleMaps("alice", Map.of(Category.OVERALL, 5), null, null,
                POSTED));

        assertFalse(truck.hasReviewBy(alice));
    }

    // hasImportedReview

    @Test
    void hasImportedReviewMatchesNameAndTime() {
        truck.addReview(Review.fromGoogleMaps("Sam P.", Map.of(Category.OVERALL, 5), null, null,
                POSTED));

        assertTrue(truck.hasImportedReview("Sam P.", POSTED));
        assertFalse(truck.hasImportedReview("Sam P.", POSTED.plusDays(1)));
        assertFalse(truck.hasImportedReview("Kai L.", POSTED));
    }

    @Test
    void hasImportedReviewIgnoresInAppReviews() {
        truck.addReview(Review.fromInApp(alice, allCategories(4), null, null, POSTED));

        assertFalse(truck.hasImportedReview("alice", POSTED));
    }
}
