package interface_adapter.review_summary;

import use_case.review_summary.ReviewSummaryOutBoundary;
import use_case.review_summary.ReviewSummaryOutputData;

import java.util.Objects;

/**
 * The presenter for the Review Summary use case.
 */
public class ReviewSummaryPresenter implements ReviewSummaryOutBoundary {
    private final ReviewSummaryViewModel viewModel;

    /**
     * Creates a new ReviewSummaryPresenter.
     *
     * @param viewModel the Review Summary view model
     */
    public ReviewSummaryPresenter(ReviewSummaryViewModel viewModel) {
        Objects.requireNonNull(viewModel);
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ReviewSummaryOutputData outputData) {
        final ReviewSummaryState state = new ReviewSummaryState();
        state.setTruckName(outputData.getTruckName());
        state.setSummary(outputData.getSummary());
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String truckName, String errorMessage) {
        final ReviewSummaryState state = new ReviewSummaryState();
        state.setTruckName(truckName);
        state.setError(errorMessage);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}
