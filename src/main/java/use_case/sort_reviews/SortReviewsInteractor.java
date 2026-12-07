package use_case.sort_reviews;

import entities.Category;
import entities.FoodTruck;
import entities.Reply;
import entities.Review;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Sorts a truck's reviews by a rating category.
 * Reviews with no score in the category come last in both directions, and
 * reviews with equal scores are ordered newest first.
 */

public class SortReviewsInteractor implements SortReviewsInputBoundary {
    private final SortReviewsDataAccessInterface trucks;
    private final SortReviewsOutputBoundary presenter;

    /**
     * Initializes the use case.
     *
     * @param trucks where trucks are loaded
     * @param presenter where results and error messages are sent
     */

    public SortReviewsInteractor(SortReviewsDataAccessInterface trucks,
                                 SortReviewsOutputBoundary presenter) {
        this.trucks = trucks;
        this.presenter = presenter;
    }

    @Override
    public void execute(SortReviewsInputData input) {
        if (StringUtils.isEmpty(input.getTruckName())) {
            presenter.prepareFailView("Please enter a truck name");
            return;
        }
        if (input.getCategory() == null || input.getDirection() == null) {
            presenter.prepareFailView("Please enter a category and direction");
            return;
        }

        FoodTruck truck;
        try {
            truck = trucks.findByName(input.getTruckName());
        } catch (TruckNotFoundException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        final List<Review> sorted = new ArrayList<>(truck.getReviews());
        sorted.sort(comparatorFor(input.getCategory(), input.getDirection()));

        final List<SortedReviewData> data = new ArrayList<>();
        for (Review review : sorted) {

            final Reply reply = review.getReply();
            final String replyText;
            if (reply == null) {
                replyText = null;
            } else {
                replyText = reply.getText();
            }

            data.add(new SortedReviewData(
                    review.getAuthorName(),
                    review.getRating(input.getCategory()),
                    review.getText(),
                    review.getTimePosted(),
                    replyText));
        }
        presenter.prepareSuccessView(new SortReviewsOutputData(input.getCategory(), data));
    }

    private Comparator<? super Review> comparatorFor(Category category, SortDirection direction) {
        return (a, b) -> {
            Integer ratingA = a.getRating(category);
            Integer ratingB = b.getRating(category);
            int newestFirst = b.getTimePosted().compareTo(a.getTimePosted());

            if (ratingA == null && ratingB == null) {
                return newestFirst;
            }

            if (ratingA == null) {
                return 1;
            }

            if (ratingB == null) {
                return -1;
            }

            if (ratingA.equals(ratingB)) {
                return newestFirst;
            }

            if (direction == SortDirection.HIGHEST_FIRST) {
                return ratingB.compareTo(ratingA);
            }
            return ratingA.compareTo(ratingB);
        };
    }
}