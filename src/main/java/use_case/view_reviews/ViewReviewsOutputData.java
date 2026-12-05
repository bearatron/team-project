package use_case.view_reviews;

import entities.Review;

import java.util.List;
import java.util.Map;

/** Reviews grouped by food truck for the browsing screen. */
public record ViewReviewsOutputData(Map<String, List<Review>> reviewsByTruck) {
    /** Copies both the map and its review lists. */
    public ViewReviewsOutputData {
        reviewsByTruck = reviewsByTruck.entrySet().stream().collect(
                java.util.stream.Collectors.toUnmodifiableMap(Map.Entry::getKey,
                        entry -> List.copyOf(entry.getValue())));
    }
}
