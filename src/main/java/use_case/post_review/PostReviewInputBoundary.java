package use_case.post_review;

/** Runs the post-review use case. */
public interface PostReviewInputBoundary {
    /**
     * Loads the current reviewer's draft for the selected truck.
     *
     * @param truckName the truck shown on the Reviews screen
     */
    void openForm(String truckName);

    /**
     * Validates and saves a review.
     *
     * @param inputData submitted review
     */
    void execute(PostReviewInputData inputData);
}
