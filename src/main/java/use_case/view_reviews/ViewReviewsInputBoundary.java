package use_case.view_reviews;

/**
 * Input boundary for the View Reviews use case.
 */
public interface ViewReviewsInputBoundary {

    /**
     * Loads the reviews of a truck, newest first.
     *
     * @param input the truck whose reviews to load
     */
    void execute(ViewReviewsInputData input);
}
