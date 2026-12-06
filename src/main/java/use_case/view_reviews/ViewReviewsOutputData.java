package use_case.view_reviews;

import java.util.List;
import java.util.Objects;

/**
 * Output data for the View Reviews use case.
 *
 * @param truckName the name of the truck
 * @param reviews   the truck's reviews, newest first (empty if it has none)
 */
public record ViewReviewsOutputData(String truckName, List<ViewedReviewData> reviews) {

    /**
     * Copies the list so it cannot be changed afterwards.
     */
    public ViewReviewsOutputData {
        Objects.requireNonNull(truckName, "truckName");
        reviews = List.copyOf(reviews);
    }
}