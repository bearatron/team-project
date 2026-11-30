package interface_adapter.import_google_reviews;

import use_case.import_google_reviews.ImportGoogleReviewsOutputBoundary;
import use_case.import_google_reviews.ImportGoogleReviewsOutputData;

/**
 * The presenter for the Import Google Maps Reviews use case.
 */
public class ImportGoogleReviewsPresenter implements ImportGoogleReviewsOutputBoundary {
    private final ImportGoogleReviewsViewModel importGoogleReviewsViewModel;

    /**
     * Creates a new ImportGoogleReviewsPresenter.
     *
     * @param importGoogleReviewsViewModel the Import Google Maps Reviews view model
     */
    public ImportGoogleReviewsPresenter(ImportGoogleReviewsViewModel importGoogleReviewsViewModel) {
        this.importGoogleReviewsViewModel = importGoogleReviewsViewModel;
    }

    @Override
    public void prepareSuccessView(ImportGoogleReviewsOutputData outputData) {
        final ImportGoogleReviewsState state = importGoogleReviewsViewModel.getState();
        String message = "Imported " + outputData.getImportedCount() + " review(s) to "
                + outputData.getTruckName();
        if (outputData.getSkippedCount() > 0) {
            message += " (" + outputData.getSkippedCount() + " skipped)";
        }
        state.setSuccessMessage(message + ".");
        state.setErrorMessage(null);
        importGoogleReviewsViewModel.setState(state);
        importGoogleReviewsViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ImportGoogleReviewsState state = importGoogleReviewsViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        importGoogleReviewsViewModel.setState(state);
        importGoogleReviewsViewModel.notifyStateChanged();
    }
}
