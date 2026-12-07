package interface_adapter.post_review;

import use_case.post_review.PostReviewDraft;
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
    public void prepareForm(PostReviewDraft draft) {
        final PostReviewState state = new PostReviewState();
        state.setDraft(new PostReviewFormData(draft.truckName(), draft.ratings(), draft.text(),
                draft.editing(), draft.maxTextLength()));
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareSuccessView(PostReviewOutputData outputData) {
        final PostReviewState state = new PostReviewState();
        final String action = outputData.updated() ? "updated" : "saved";
        state.setMessage("Your review for " + outputData.truckName() + " was " + action + ".");
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final PostReviewState state = new PostReviewState();
        state.setMessage(errorMessage);
        state.setError(true);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}
