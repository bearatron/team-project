package interface_adapter.sort_reviews;

import entities.Review;
import use_case.sort_reviews.SortReviewsOutputBoundary;
import use_case.sort_reviews.SortReviewsOutputData;
import use_case.sort_reviews.SortedReviewData;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the result of sorting reviews into text for the screen.
 * It implements the use case's output boundary, so the use case never
 * depends on how results are displayed.
 */
public class SortReviewsPresenter implements SortReviewsOutputBoundary {
    private final SortReviewsViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the view model that the screen listens to
     */
    public SortReviewsPresenter(SortReviewsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SortReviewsOutputData output) {
        List<ReviewRow> rows = new ArrayList<>();
        for (SortedReviewData review : output.reviews()) {
            rows.add(toRow(review));
        }
        viewModel.setState(new SortReviewsState(rows, null));
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(new SortReviewsState(new ArrayList<>(), errorMessage));
        viewModel.notifyStateChanged();
    }

    private ReviewRow toRow(SortedReviewData review) {
        final String scoreText;
        if (review.score() == null) {
            scoreText = "Not rated";
        } else {
            scoreText = review.score() + "/" + Review.MAX_SCORE;
        }

        final String text;
        if (review.text() == null) {
            text = "";
        } else {
            text = review.text();
        }

        final String replyText;
        if (review.replyText() == null) {
            replyText = "";
        } else {
            replyText = review.replyText();
        }

        return new ReviewRow(
                review.authorName(),
                scoreText,
                text,
                review.timePosted().toLocalDate().toString(), review.timePosted(),
                replyText);
    }
}