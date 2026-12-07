package interface_adapter.review_summary;

import use_case.review_summary.ReviewSummaryInputBoundary;
import use_case.review_summary.ReviewSummaryInputData;

/**
 * The controller for the Review Summary use case.
 */
public class ReviewSummaryController {
    private final ReviewSummaryInputBoundary interactor;

    /**
     * Creates a new ReviewSummaryController.
     *
     * @param interactor the Review Summary interactor
     */
    public ReviewSummaryController(ReviewSummaryInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Runs the Review Summary use case with the given truck.
     *
     * @param truckName the name of the truck whose reviews are to be summarized.
     */
    public void execute(String truckName) {
        final ReviewSummaryInputData inputData = new ReviewSummaryInputData(truckName);
        interactor.execute(inputData);
    }
}
