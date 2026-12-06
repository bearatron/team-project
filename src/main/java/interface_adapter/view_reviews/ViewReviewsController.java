package interface_adapter.view_reviews;

import use_case.view_reviews.ViewReviewsInputBoundary;
import use_case.view_reviews.ViewReviewsInputData;

/**
 * Passes the user's request to load a truck's reviews to the use case.
 */
public class ViewReviewsController {
    private final ViewReviewsInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the View Reviews use case
     */
    public ViewReviewsController(ViewReviewsInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Loads the reviews of a truck.
     *
     * @param truckName the name of the truck
     */
    public void execute(String truckName) {
        interactor.execute(new ViewReviewsInputData(truckName));
    }
}
