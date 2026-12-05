package use_case.post_review;

/** Presents the result of posting a review. */
public interface PostReviewOutputBoundary {
    /**
     * Presents a saved review.
     *
     * @param outputData saved review details
     */
    void prepareSuccessView(PostReviewOutputData outputData);

    /**
     * Presents a validation or storage error.
     *
     * @param errorMessage the error to show
     */
    void prepareFailView(String errorMessage);
}
