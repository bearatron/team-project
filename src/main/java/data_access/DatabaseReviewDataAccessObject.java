package data_access;

import entities.Review;
import use_case.post_review.PostReviewDataAccessInterface;

import java.util.List;

/** Adapts the shared application database to review use cases. */
public class DatabaseReviewDataAccessObject implements PostReviewDataAccessInterface {
    private final ReviewStorage reviewStorage;

    /** Creates the adapter. */
    public DatabaseReviewDataAccessObject(ReviewStorage reviewStorage) {
        this.reviewStorage = reviewStorage;
    }

    @Override
    public List<Review> findReviews(String truckName) {
        return reviewStorage.findReviews(truckName);
    }

    @Override
    public void saveReview(String truckName, Review review) {
        reviewStorage.saveReview(truckName, review);
    }

    @Override
    public void updateReview(String truckName, Review review) {
        reviewStorage.updateReview(truckName, review);
    }
}
