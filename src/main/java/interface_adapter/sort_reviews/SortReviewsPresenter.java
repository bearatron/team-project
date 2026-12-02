package interface_adapter.sort_reviews;

import entities.Category;
import entities.Review;
import java.util.ArrayList;
import java.util.List;
import use_case.sort_reviews.SortReviewsOutputBoundary;
import use_case.sort_reviews.SortReviewsOutputData;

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
        for (Review review : output.reviews()) {
            rows.add(toRow(review, output.category()));
        }
        viewModel.setState(new SortReviewsState(rows, null));
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(new SortReviewsState(new ArrayList<>(), errorMessage));
        viewModel.notifyStateChanged();
    }

    private ReviewRow toRow(Review review, Category category) {
        Integer score = review.getRating(category);
        String scoreText = (score == null) ? "Not rated" : score + "/" + Review.MAX_SCORE;
        String text = (review.getText() == null) ? "" : review.getText();

        return new ReviewRow(
                review.getAuthorName(),
                scoreText,
                text,
                review.getTimePosted().toLocalDate().toString());
    }
}
