package interface_adapter.post_review;

import entities.Category;
import use_case.post_review.PostReviewInputBoundary;
import use_case.post_review.PostReviewInputData;

import java.util.Map;

/** Sends review form submissions to the post-review use case. */
public class PostReviewController {
    private final PostReviewInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor post-review use case
     */
    public PostReviewController(PostReviewInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Opens the form for the currently selected truck.
     *
     * @param truckName the truck shown in the Reviews screen
     */
    public void openForm(String truckName) {
        interactor.openForm(truckName);
    }

    /**
     * Submits a review, optionally updating an existing review.
     *
     * @param truckName reviewed food truck
     * @param ratings scores by category
     * @param text optional review text
     * @param editing whether to update a saved review
     */
    public void execute(String truckName, Map<Category, Integer> ratings, String text,
                        boolean editing) {
        interactor.execute(new PostReviewInputData(truckName, ratings, text, editing));
    }
}
