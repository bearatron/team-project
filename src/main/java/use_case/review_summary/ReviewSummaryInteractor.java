package use_case.review_summary;

import entities.FoodTruck;
import entities.Review;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The interactor for the Review Summary use case.
 */
public class ReviewSummaryInteractor implements ReviewSummaryInputBoundary {
    static final String TRUCK_NOT_FOUND = "This truck no longer exists.";
    static final String NO_REVIEWS = "This truck has no reviews to summarize yet.";
    static final String NO_WRITTEN_REVIEWS = "This truck has no written reviews to summarize yet.";
    static final String SUMMARY_FAILED = "Summary unavailable right now. Please try again later.";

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
        final String truckName = inputData.getTruckName();
        final FoodTruck truck = truckStorage.getTruck(truckName);

        if (truck == null) {
            presenter.prepareFailView(truckName, TRUCK_NOT_FOUND);
            return;
        }

        final List<Review> reviews = truck.getReviews();
        if (reviews.isEmpty()) {
            presenter.prepareFailView(truckName, NO_REVIEWS);
            return;
        }

        // Only reviews with written comments can be summarized
        final List<String> textualReviews = new ArrayList<>();
        for (Review review : reviews) {
            final String comment = review.getText();
            if (comment != null && !comment.isBlank()) {
                textualReviews.add(comment.strip());
            }
        }

        if (textualReviews.isEmpty()) {
            presenter.prepareFailView(truckName, NO_WRITTEN_REVIEWS);
            return;
        }

        final String summary = summarizer.summarizeReviews(textualReviews);

        if (summary == null || summary.isBlank()) {
            presenter.prepareFailView(truckName, SUMMARY_FAILED);
        } else {
            presenter.prepareSuccessView(new ReviewSummaryOutputData(truckName, summary.strip()));
        }
    }
}
