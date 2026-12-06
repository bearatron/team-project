package interface_adapter.review_summary;

import org.apache.commons.lang3.Validate;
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
        if (outputData.getSummary() == null) {
            return;
        }

        final ReviewSummaryState state = viewModel.getState();
        state.setSummary(outputData.getSummary());
        state.setError(null);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ReviewSummaryState state = viewModel.getState();
        state.setError(errorMessage);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}
