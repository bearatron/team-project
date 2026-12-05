package interface_adapter.reviews;

import use_case.view_reviews.ViewReviewsOutputBoundary;
import use_case.view_reviews.ViewReviewsOutputData;

/** Converts review browsing results to view state. */
public class ReviewBrowserPresenter implements ViewReviewsOutputBoundary {
    private final ReviewBrowserViewModel viewModel;

    /** Creates the presenter. */
    public ReviewBrowserPresenter(ReviewBrowserViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewReviewsOutputData outputData) {
        final ReviewBrowserState state = viewModel.getState();
        state.setReviewsByTruck(outputData.reviewsByTruck());
        state.setErrorMessage(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        final ReviewBrowserState state = viewModel.getState();
        state.setErrorMessage(message);
        viewModel.notifyStateChanged();
    }
}
