package interface_adapter.post_review;

import entities.Category;
import use_case.post_review.PostReviewInputBoundary;
import use_case.post_review.PostReviewInputData;

import java.awt.Image;
import java.util.List;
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
     * Submits a review.
     *
     * @param truckName reviewed food truck
     * @param ratings scores by category
     * @param text optional review text
     */
    public void execute(String truckName, Map<Category, Integer> ratings, String text) {
        interactor.execute(new PostReviewInputData(truckName, ratings, text));
    }

    /** Submits a review with photos, optionally updating an existing review. */
    public void execute(String truckName, Map<Category, Integer> ratings, String text,
                        List<Image> photos, boolean editing) {
        interactor.execute(new PostReviewInputData(truckName, ratings, text, photos, editing));
    }
}
