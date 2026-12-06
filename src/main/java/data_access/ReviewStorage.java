package data_access;

import entities.Review;

import java.util.List;

/** Persistence operations for reviews attached to food trucks. */
public interface ReviewStorage {
    /** Loads reviews for a truck, newest first. */
    List<Review> findReviews(String truckName);

    /** Saves a new in-app review. */
    void saveReview(String truckName, Review review);

    /** Replaces the ratings, text and photos of an existing in-app review. */
    void updateReview(String truckName, Review review);
}
