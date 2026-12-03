package use_case.import_google_reviews;

import entities.Category;
import entities.FoodTruck;
import entities.Review;
import entities.User;
import entities.UserType;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * The interactor for the Import Google Maps Reviews use case.
 *
 * <p>Imported reviews only rate {@link Category#OVERALL}; the other
 * categories are left blank.
 */
public class ImportGoogleReviewsInteractor implements ImportGoogleReviewsInputBoundary {

    /** The most reviews one import brings in (the Google Maps API limit). */
    public static final int GOOGLE_IMPORT_MAX = 5;

    private final ImportGoogleReviewsFoodTruckDataAccessInterface foodTruckDataAccessObject;
    private final GoogleMapsReviewGateway gateway;
    private final ImportGoogleReviewsOutputBoundary importGoogleReviewsPresenter;

    /**
     * Creates a new ImportGoogleReviewsInteractor.
     *
     * @param foodTruckDataAccessObject the data access object
     * @param gateway fetches reviews from Google Maps
     * @param importGoogleReviewsPresenter the output boundary
     */
    public ImportGoogleReviewsInteractor(
            ImportGoogleReviewsFoodTruckDataAccessInterface foodTruckDataAccessObject,
            GoogleMapsReviewGateway gateway,
            ImportGoogleReviewsOutputBoundary importGoogleReviewsPresenter) {
        this.foodTruckDataAccessObject = foodTruckDataAccessObject;
        this.gateway = gateway;
        this.importGoogleReviewsPresenter = importGoogleReviewsPresenter;
    }

    @Override
    public void execute(ImportGoogleReviewsInputData inputData) {
        // 1. Check the user is an owner with a truck
        final User user = foodTruckDataAccessObject.getUser(inputData.getUsername());
        final FoodTruck truck = foodTruckDataAccessObject.getTruckByOwner(inputData.getUsername());
        if (user == null || user.getUserType() != UserType.OWNER || truck == null) {
            importGoogleReviewsPresenter.prepareFailView(
                    "You must be an owner with a registered truck.");
            return;
        }
        if (StringUtils.isBlank(inputData.getListingId())) {
            importGoogleReviewsPresenter.prepareFailView("Please enter your Google Maps listing.");
            return;
        }

        // 2. Fetch the reviews; if the service fails, nothing is imported
        final List<GoogleMapsReviewData> fetched;
        try {
            fetched = gateway.fetchReviews(inputData.getListingId());
        } catch (ListingNotFoundException exception) {
            importGoogleReviewsPresenter.prepareFailView(
                    "That Google Maps listing could not be found.");
            return;
        } catch (ReviewImportException exception) {
            importGoogleReviewsPresenter.prepareFailView(
                    "Google Maps is unavailable right now, so no reviews were imported.");
            return;
        }

        // 3. Add each new review to the truck, skipping duplicates and invalid ones
        int imported = 0;
        int skipped = 0;
        for (GoogleMapsReviewData data : fetched.subList(0,
                Math.min(fetched.size(), GOOGLE_IMPORT_MAX))) {
            if (data.getTimePosted() == null
                    || truck.hasImportedReview(data.getAuthorDisplayName(), data.getTimePosted())) {
                skipped++;
                continue;
            }
            try {
                truck.addReview(Review.fromGoogleMaps(data.getAuthorDisplayName(),
                        Map.of(Category.OVERALL, data.getRating()), data.getText(), null,
                        data.getTimePosted()));
                imported++;
            } catch (IllegalArgumentException exception) {
                // Google sent a review the entity rejects, such as a blank name
                // or a rating outside 1 to 5
                skipped++;
            }
        }

        // 4. Save the truck once, with all the new reviews on it
        if (imported > 0) {
            foodTruckDataAccessObject.save(truck);
        }
        importGoogleReviewsPresenter.prepareSuccessView(
                new ImportGoogleReviewsOutputData(truck.getName(), imported, skipped));
    }
}
