package interface_adapter.view_reviews;

import java.util.List;

/**
 * What the View Reviews screen is showing: the truck, its reviews, or an error.
 */
public class ViewReviewsState {
    private final String truckName;
    private final List<ReviewEntry> reviews;
    private final String errorMessage;

    /**
     * Creates a state.
     *
     * @param truckName    the truck whose reviews are shown
     * @param reviews      the reviews to show, newest first
     * @param errorMessage the error to show, or {@code null} if there is none
     */
    public ViewReviewsState(String truckName, List<ReviewEntry> reviews, String errorMessage) {
        this.truckName = truckName;
        this.reviews = List.copyOf(reviews);
        this.errorMessage = errorMessage;
    }

    /**
     * Returns the truck name.
     *
     * @return the truck name
     */
    public String getTruckName() {
        return truckName;
    }

    /**
     * Returns the reviews to show.
     *
     * @return the reviews, newest first
     */
    public List<ReviewEntry> getReviews() {
        return reviews;
    }

    /**
     * Returns the error message.
     *
     * @return the error, or {@code null} if there is none
     */
    public String getErrorMessage() {
        return errorMessage;
    }
}
