package app;

import use_case.import_google_reviews.GoogleMapsReviewData;
import use_case.import_google_reviews.GoogleMapsReviewGateway;
import use_case.import_google_reviews.ListingNotFoundException;
import use_case.import_google_reviews.ReviewImportException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TEMPORARY TEST UI (part of ReviewTestApp; not meant to be merged as-is).
 *
 * <p>A fake Google Maps gateway with canned
 * listings, so the import use case can be tried without an API key.
 *
 * <ul>
 *     <li>{@code taco-truck}: 4 reviews, one with an invalid rating</li>
 *     <li>{@code busy-listing}: 7 reviews, so only 5 are imported</li>
 *     <li>{@code empty-listing}: no reviews</li>
 *     <li>{@code service-down}: the service fails</li>
 *     <li>anything else: the listing is not found</li>
 * </ul>
 */
public class DemoGoogleMapsReviewGateway implements GoogleMapsReviewGateway {

    /** The listing identifiers this fake knows about, for the UI's dropdown. */
    public static final String[] LISTINGS = {
        "taco-truck", "busy-listing", "empty-listing", "service-down", "not-a-real-listing",
    };

    private static final LocalDateTime BASE_TIME = LocalDateTime.of(2026, 10, 1, 12, 0);

    @Override
    public List<GoogleMapsReviewData> fetchReviews(String listingId)
            throws ListingNotFoundException, ReviewImportException {
        final List<GoogleMapsReviewData> reviews = new ArrayList<>();
        switch (listingId) {
            case "taco-truck" -> {
                reviews.add(review("Sam P.", 5, "Best al pastor on campus", 1));
                reviews.add(review("Kai L.", 4, "Long line but worth it", 2));
                reviews.add(review("Jordan M.", 3, null, 3));
                reviews.add(review("Broken Data", 9, "Rating out of range", 4));
            }
            case "busy-listing" -> {
                for (int day = 1; day <= 7; day++) {
                    reviews.add(review("Reviewer " + day, 1 + day % 5, "Review " + day, day));
                }
            }
            case "empty-listing" -> {
                // No reviews
            }
            case "service-down" -> throw new ReviewImportException("simulated outage", null);
            default -> throw new ListingNotFoundException(listingId);
        }
        return reviews;
    }

    private static GoogleMapsReviewData review(String name, int rating, String text, int day) {
        return new GoogleMapsReviewData(name, rating, text, BASE_TIME.plusDays(day));
    }
}
