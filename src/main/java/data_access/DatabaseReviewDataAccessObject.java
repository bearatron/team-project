package data_access;

import entities.Review;
import use_case.post_review.PostReviewDataAccessInterface;

import java.util.List;

/**
 * DAO for the Post Review use case that reads and writes reviews through a
 * {@link ReviewStorage}, such as the {@link DataBase}.
 */
public class DatabaseReviewDataAccessObject implements PostReviewDataAccessInterface {
    private final ReviewStorage reviewStorage;

    /**
     * Creates a DAO backed by the given storage.
     *
     * @param reviewStorage where reviews are stored, for example the DataBase
     */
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