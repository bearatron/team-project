package use_case.review_summary;

import entities.FoodTruck;
import entities.Review;

import java.util.*;

/**
 * The interactor for the Review Summary use case.
 */
public class ReviewSummaryInteractor implements ReviewSummaryInputBoundary {
    private final ReviewSummaryDataAccessInterface truckStorage;
    private final ReviewSummarizerDataAccessInterface summarizer;
    private final ReviewSummaryOutBoundary presenter;

    /**
     * Creates a new ReviewSummaryInteractor.
     *
     * @param truckStorage the data access object
     * @param summarizer the summarizer
     * @param presenter the output boundary
     */
    public ReviewSummaryInteractor(ReviewSummaryDataAccessInterface truckStorage,
                                   ReviewSummarizerDataAccessInterface summarizer,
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
        FoodTruck truck = truckStorage.getTruck(inputData.getTruckName());

        if (truck == null) {
            presenter.prepareFailView("Truck with name not found.");
            return;
        }

        List<Review> reviews = truck.getReviews();

        if (reviews.isEmpty()) {
            presenter.prepareFailView("Truck has no reviews.");
            return;
        }

        List<String> textualReviews = new ArrayList<>();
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
