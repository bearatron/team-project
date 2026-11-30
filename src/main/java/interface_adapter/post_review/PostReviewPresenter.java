package interface_adapter.post_review;

import use_case.post_review.PostReviewOutputBoundary;
import use_case.post_review.PostReviewOutputData;

/**
 * The presenter for the Post a Review use case.
 */
public class PostReviewPresenter implements PostReviewOutputBoundary {
    private final PostReviewViewModel postReviewViewModel;

    /**
     * Creates a new PostReviewPresenter.
     *
     * @param postReviewViewModel the Post a Review view model
     */
    public PostReviewPresenter(PostReviewViewModel postReviewViewModel) {
        this.postReviewViewModel = postReviewViewModel;
    }

    @Override
    public void prepareSuccessView(PostReviewOutputData outputData) {
        final PostReviewState state = postReviewViewModel.getState();
        String message = "Your review of " + outputData.getTruckName() + " was posted";
        if (outputData.getImagesAttached() > 0) {
            message += " with " + outputData.getImagesAttached() + " image(s)";
        }
        state.setSuccessMessage(message + ".");
        state.setSkippedImages(outputData.getSkippedImages());
        state.setErrorMessage(null);
        state.setText("");
        postReviewViewModel.setState(state);
        postReviewViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final PostReviewState state = postReviewViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        postReviewViewModel.setState(state);
        postReviewViewModel.notifyStateChanged();
    }
}
