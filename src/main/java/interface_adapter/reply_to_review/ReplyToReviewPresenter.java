package interface_adapter.reply_to_review;

import use_case.reply_to_review.ReplyToReviewOutputData;
import use_case.reply_to_review.ReplyToReviewViewOutputBoundary;

/**
 * Turns the result of replying to a review into text to be shown.
 */
public class ReplyToReviewPresenter implements ReplyToReviewViewOutputBoundary {
    private final ReplyToReviewViewModel viewModel;
    /**
     * Creates the presenter.
     *
     * @param viewModel the view model of the presenter
     */

    public ReplyToReviewPresenter(ReplyToReviewViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ReplyToReviewOutputData output) {
        final ReplyToReviewState state = new ReplyToReviewState();
        state.setSuccessMessage("Your reply to " + output.getReviewerName()
                + "'s review was posted.");
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ReplyToReviewState state = new ReplyToReviewState();
        state.setErrorMessage(errorMessage);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}
