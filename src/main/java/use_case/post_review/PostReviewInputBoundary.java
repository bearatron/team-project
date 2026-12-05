package use_case.post_review;

/** Runs the post-review use case. */
public interface PostReviewInputBoundary {
    /**
     * Validates and saves a review.
     *
     * @param inputData submitted review
     */
    void execute(PostReviewInputData inputData);
}
