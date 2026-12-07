package interface_adapter.sort_reviews;

import java.util.List;

/**
 * What the sort reviews screen currently shows. This is either the rows, or an error message.
 */
public class SortReviewsState {
    private final List<ReviewRow> reviews;
    private final String errorMessage;

    /**
     * Creates a state.
     *
     * @param reviews the rows to show. Empty if there are none
     * @param errorMessage the error to show, or {@code null} if there is none
     */
    public SortReviewsState(List<ReviewRow> reviews, String errorMessage) {
        this.reviews = List.copyOf(reviews);
        this.errorMessage = errorMessage;
    }

    public List<ReviewRow> getReviews() {
        return reviews;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}