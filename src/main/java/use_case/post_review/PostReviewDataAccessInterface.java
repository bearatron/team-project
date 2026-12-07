package use_case.post_review;

import entities.Review;

import java.util.List;

/** Loads and persists user reviews independently of the storage technology. */
public interface PostReviewDataAccessInterface {
    /**
     * Returns reviews saved for a truck.
     *
     * @param truckName the food truck name
     * @return saved reviews in posting order
     */
    List<Review> findReviews(String truckName);

    /**
     * Persists one review for a truck.
     *
     * @param truckName the food truck name
     * @param review review to store
     */
    void saveReview(String truckName, Review review);

    /** Replaces the signed-in reviewer's existing review for a truck. */
    void updateReview(String truckName, Review review);
}
