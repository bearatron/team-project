package interface_adapter.post_review;

import entities.Category;
import use_case.post_review.PostReviewInputBoundary;
import use_case.post_review.PostReviewInputData;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * The controller for the Post a Review use case.
 */
public class PostReviewController {
    private final PostReviewInputBoundary postReviewUseCaseInteractor;

    /**
     * Creates a new PostReviewController.
     *
     * @param postReviewUseCaseInteractor the Post a Review interactor
     */
    public PostReviewController(PostReviewInputBoundary postReviewUseCaseInteractor) {
        this.postReviewUseCaseInteractor = postReviewUseCaseInteractor;
    }

    /**
     * Executes the Post a Review use case.
     *
     * @param username the logged-in user
     * @param truckName the name of the truck being reviewed
     * @param ratings the score the user chose for each category
     * @param text the optional review text
     * @param imageFiles the image files the user attached, or null for none
     */
    public void execute(String username, String truckName, Map<Category, Integer> ratings,
                        String text, List<File> imageFiles) {
        final PostReviewInputData inputData =
                new PostReviewInputData(username, truckName, ratings, text, imageFiles);
        postReviewUseCaseInteractor.execute(inputData);
    }
}
