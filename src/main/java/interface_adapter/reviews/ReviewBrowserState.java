package interface_adapter.reviews;

import entities.Review;

import java.util.List;
import java.util.Map;

/** State shown by the review browser. */
public class ReviewBrowserState {
    private Map<String, List<Review>> reviewsByTruck = Map.of();
    private String errorMessage;

    /** Returns reviews grouped by truck. */
    public Map<String, List<Review>> getReviewsByTruck() {
        return reviewsByTruck;
    }

    /** Replaces the loaded reviews. */
    public void setReviewsByTruck(Map<String, List<Review>> reviews) {
        reviewsByTruck = Map.copyOf(reviews);
    }

    /** Returns the latest error, if any. */
    public String getErrorMessage() {
        return errorMessage;
    }

    /** Sets the latest error. */
    public void setErrorMessage(String message) {
        errorMessage = message;
    }
}
