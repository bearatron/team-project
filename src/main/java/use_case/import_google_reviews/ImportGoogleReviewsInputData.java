package use_case.import_google_reviews;

/**
 * The input data for the Import Google Maps Reviews use case.
 */
public class ImportGoogleReviewsInputData {
    private final String listingId;

    /**
     * Creates the input data for importing Google Maps reviews.
     *
     * @param listingId the identifier of the truck's Google Maps listing
     */
    public ImportGoogleReviewsInputData(String listingId) {
        this.listingId = listingId;
    }

    String getListingId() {
        return listingId;
    }
}
