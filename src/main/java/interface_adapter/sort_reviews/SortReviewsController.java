package interface_adapter.sort_reviews;

import entities.Category;
import use_case.sort_reviews.SortDirection;
import use_case.sort_reviews.SortReviewsInputBoundary;
import use_case.sort_reviews.SortReviewsInputData;

/**
 * Passes what the user chose on the screen to the sort-reviews use case.
 */
public class SortReviewsController {
    private final SortReviewsInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the use case to call
     */
    public SortReviewsController(SortReviewsInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Sorts through a truck's reviews. The result reaches the screen
     * through the presenter or the view model.
     *
     * @param truckName the truck identifier
     * @param category the rating category to sort by
     * @param direction decides which direction to sort by
     */

    public void execute(String truckName, Category category, SortDirection direction) {
        interactor.execute(new SortReviewsInputData(truckName, category, direction));
    }
}