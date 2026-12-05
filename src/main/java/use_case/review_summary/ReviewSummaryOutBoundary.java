package use_case.review_summary;

/**
 * Output boundary for the Review Summary use case.
 */
public interface ReviewSummaryOutBoundary {

    /**
     * Prepares the success view.
     *
     * @param outputData the added item's details
     */
    void prepareSuccessView(ReviewSummaryOutputData outputData);

    /**
     * Prepares the failure view.
     *
     * @param errorMessage why the item could not be added
     */
    void prepareFailView(String errorMessage);
}
