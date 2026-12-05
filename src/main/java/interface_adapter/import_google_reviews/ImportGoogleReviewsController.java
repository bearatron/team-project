package interface_adapter.import_google_reviews;

import use_case.import_google_reviews.ImportGoogleReviewsInputBoundary;
import use_case.import_google_reviews.ImportGoogleReviewsInputData;

/**
 * The controller for the Import Google Maps Reviews use case.
 */
public class ImportGoogleReviewsController {
    private final ImportGoogleReviewsInputBoundary importGoogleReviewsUseCaseInteractor;

    /**
     * Creates a new ImportGoogleReviewsController.
     *
     * @param importGoogleReviewsUseCaseInteractor the Import Google Maps Reviews interactor
     */
    public ImportGoogleReviewsController(
            ImportGoogleReviewsInputBoundary importGoogleReviewsUseCaseInteractor) {
        this.importGoogleReviewsUseCaseInteractor = importGoogleReviewsUseCaseInteractor;
    }

    /**
     * Executes the Import Google Maps Reviews use case.
     *
     * @param listingId the identifier of the truck's Google Maps listing
     */
    public void execute(String listingId) {
        final ImportGoogleReviewsInputData inputData = new ImportGoogleReviewsInputData(listingId);
        importGoogleReviewsUseCaseInteractor.execute(inputData);
    }
}
