package use_case.view_reviews;

import use_case.post_review.PostReviewDataAccessInterface;

import java.util.LinkedHashMap;
import java.util.Map;

/** Loads review data through the storage boundary. */
public class ViewReviewsInteractor implements ViewReviewsInputBoundary {
    private final PostReviewDataAccessInterface reviewDataAccess;
    private final ViewReviewsOutputBoundary presenter;

    /** Creates the review browsing use case. */
    public ViewReviewsInteractor(PostReviewDataAccessInterface reviewDataAccess,
                                 ViewReviewsOutputBoundary presenter) {
        this.reviewDataAccess = reviewDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewReviewsInputData inputData) {
        try {
            final Map<String, java.util.List<entities.Review>> reviews = new LinkedHashMap<>();
            for (String truckName : inputData.truckNames()) {
                reviews.put(truckName, reviewDataAccess.findReviews(truckName));
            }
            presenter.prepareSuccessView(new ViewReviewsOutputData(reviews));
        } catch (RuntimeException exception) {
            presenter.prepareFailView("Saved reviews could not be loaded.");
        }
    }
}
