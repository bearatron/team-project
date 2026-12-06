package interface_adapter.view_reviews;

import entities.Category;
import entities.Review;
import use_case.view_reviews.ViewReviewsOutputBoundary;
import use_case.view_reviews.ViewReviewsOutputData;
import use_case.view_reviews.ViewedReviewData;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

/**
 * Turns the View Reviews result into text the screen can show.
 */
public class ViewReviewsPresenter implements ViewReviewsOutputBoundary {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String SEPARATOR = " · ";

    private final ViewReviewsViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the view model to update
     */
    public ViewReviewsPresenter(ViewReviewsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewReviewsOutputData output) {
        final List<ReviewEntry> entries = new ArrayList<>();
        for (ViewedReviewData review : output.reviews()) {
            entries.add(toEntry(review));
        }
        viewModel.setState(new ViewReviewsState(output.truckName(), entries, null));
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(new ViewReviewsState(
                viewModel.getState().getTruckName(), new ArrayList<>(), errorMessage));
        viewModel.notifyStateChanged();
    }

    private ReviewEntry toEntry(ViewedReviewData review) {
        final String header = review.authorName() + SEPARATOR + pretty(review.source())
                + SEPARATOR + format(review.timePosted());

        final StringJoiner ratings = new StringJoiner(SEPARATOR);
        for (Category category : Category.values()) {
            final Integer score = review.ratings().get(category);
            if (score != null) {
                ratings.add(pretty(category.name()) + " " + score + "/" + Review.MAX_SCORE);
            }
        }

        final String text;
        if (review.text() == null) {
            text = "";
        } else {
            text = review.text();
        }

        final String replyHeader;
        if (review.replyText() == null) {
            replyHeader = null;
        } else {
            replyHeader = "Owner reply" + SEPARATOR + format(review.replyTimestamp());
        }

        return new ReviewEntry(header, ratings.toString(), text, review.photos(),
                replyHeader, review.replyText());
    }

    private static String format(LocalDateTime time) {
        return time.format(DATE_FORMAT);
    }

    /**
     * Turns a constant such as {@code FOOD_QUALITY} into "Food quality".
     */
    private static String pretty(String constant) {
        final String lower = constant.toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
