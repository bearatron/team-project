package use_case.review_summary;

import entities.FoodTruck;
import entities.Review;
import data_access.FoodTruckStorage;

import java.util.*;

/**
 * The interactor for the Review Summary use case.
 */
public class ReviewSummaryInteractor implements ReviewSummaryInputBoundary {
    private final FoodTruckStorage truckStorage;
    private final SummarizeReviews summarizer;
    private final ReviewSummaryOutBoundary presenter;

    /**
     * Creates a new ReviewSummaryInteractor.
     *
     * @param truckStorage the data access object
     * @param summarizer the summarizer
     * @param presenter the output boundary
     */
    public ReviewSummaryInteractor(FoodTruckStorage truckStorage,
                                 SummarizeReviews summarizer,
                                 ReviewSummaryOutBoundary presenter) {
        Objects.requireNonNull(truckStorage);
        Objects.requireNonNull(summarizer);
        Objects.requireNonNull(presenter);

        this.truckStorage = truckStorage;
        this.summarizer = summarizer;
        this.presenter = presenter;
    }

    @Override
    public void execute(ReviewSummaryInputData inputData) {
        FoodTruck truck = truckStorage.loadFoodTruck(inputData.getTruckName());

        if (truck == null) {
            presenter.prepareFailView("Truck with name not found.");
            return;
        }

        List<Review> reviews = truck.getReviews();

        if (reviews.isEmpty()) {
            presenter.prepareFailView("Truck has no reviews.");
            return;
        }

        Set<String> textualReviews = new HashSet<>();
        for (Review review : reviews) {
            String comment = review.getText();
            if (comment != null) {
                textualReviews.add(comment);
            }
        }

        String summary = summarizer.summarizeReviews(textualReviews);

        if (summary == null) {
            presenter.prepareFailView("Failed to summarize reviews.");
        } else {
            presenter.prepareSuccessView(new ReviewSummaryOutputData(summary));
        }
    }
}
