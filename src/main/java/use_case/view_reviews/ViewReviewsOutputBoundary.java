package use_case.view_reviews;

/**
 * Output boundary for the View Reviews use case.
 */
public interface ViewReviewsOutputBoundary {

    /**
     * Presents the truck's reviews.
     *
     * @param output the reviews, newest first (empty if the truck has none)
     */
    void prepareSuccessView(ViewReviewsOutputData output);

    /**
     * Presents an error.
     *
     * @param errorMessage a message that can be shown to the user
     */
    void prepareFailView(String errorMessage);
}
