package use_case.review_summary;

/**
 * Output boundary for the Review Summary use case.
 */
public interface ReviewSummaryOutBoundary {

    /**
     * Prepares the success view.
     *
     * @param outputData the truck's name and the summary of its reviews
     */
    void prepareSuccessView(ReviewSummaryOutputData outputData);

    /**
     * Prepares the failure view.
     *
     * @param truckName the truck whose reviews couldn't be summarized
     * @param errorMessage why the reviews couldn't be summarized
     */
    void prepareFailView(String truckName, String errorMessage);
}
