package interface_adapter.reviews;

import use_case.view_reviews.ViewReviewsInputBoundary;
import use_case.view_reviews.ViewReviewsInputData;

import java.util.List;

/** Sends a list of truck names to the review browsing use case. */
public class ReviewBrowserController {
    private final ViewReviewsInputBoundary interactor;

    /** Creates the controller. */
    public ReviewBrowserController(ViewReviewsInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Reloads saved reviews for the given trucks. */
    public void execute(List<String> truckNames) {
        interactor.execute(new ViewReviewsInputData(truckNames));
    }
}
