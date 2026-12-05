package interface_adapter.post_review;

import use_case.post_review.PostReviewOutputBoundary;
import use_case.post_review.PostReviewOutputData;

/** Converts post-review results into view state. */
public class PostReviewPresenter implements PostReviewOutputBoundary {
    private final PostReviewViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel review view model
     */
    public PostReviewPresenter(PostReviewViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(PostReviewOutputData outputData) {
        final PostReviewState state = viewModel.getState();
        final String action = outputData.updated() ? "updated" : "saved";
        state.setMessage("Your review for " + outputData.truckName() + " was " + action + ".");
        state.setError(false);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final PostReviewState state = viewModel.getState();
        state.setMessage(errorMessage);
        state.setError(true);
        viewModel.notifyStateChanged();
    }
}
