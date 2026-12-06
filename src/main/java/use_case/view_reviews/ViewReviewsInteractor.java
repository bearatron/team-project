package use_case.view_reviews;

import entities.FoodTruck;
import entities.Reply;
import entities.Review;

import java.awt.Image;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Interactor for the View Reviews use case. It is read-only.
 */
public class ViewReviewsInteractor implements ViewReviewsInputBoundary {
    private final ViewReviewsDataAccessInterface dataAccess;
    private final ViewReviewsOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess the data access used to find the truck
     * @param presenter  the presenter that shows the result
     */
    public ViewReviewsInteractor(ViewReviewsDataAccessInterface dataAccess,
                                 ViewReviewsOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewReviewsInputData input) {
        final String truckName = input.getTruckName();
        if (truckName == null || truckName.isBlank()) {
            presenter.prepareFailView("Please choose a truck.");
            return;
        }

        final FoodTruck truck = dataAccess.getTruckByName(truckName);
        if (truck == null) {
            presenter.prepareFailView("No truck named: " + truckName);
            return;
        }

        // Copy first so the truck's own list is never reordered
        final List<Review> newestFirst = new ArrayList<>(truck.getReviews());
        newestFirst.sort(Comparator.comparing(Review::getTimePosted).reversed());

        final List<ViewedReviewData> reviews = new ArrayList<>();
        for (Review review : newestFirst) {
            reviews.add(toData(review));
        }
        presenter.prepareSuccessView(new ViewReviewsOutputData(truck.getName(), reviews));
    }

    private ViewedReviewData toData(Review review) {
        final Reply reply = review.getReply();
        final List<Image> photos = review.getPhotos() == null ? List.of() : review.getPhotos();
        return new ViewedReviewData(
                review.getAuthorName(),
                review.getSource().name(),
                review.getRatings(),
                review.getText(),
                photos,
                review.getTimePosted(),
                reply == null ? null : reply.getText(),
                reply == null ? null : reply.getTimestamp());
    }
}
