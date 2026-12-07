package data_access;

import entities.FoodTruck;
import entities.Review;

import java.util.Set;

/**
 * An outside source of reviews
 */
public interface OutSideReviewSource {

    /**
     * Gets reviews from the outside source for the given truck.
     *
     * @param truck the reviews to be related to
     * @return a set of reviews related to the truck
     */
    Set<Review> getReviews(FoodTruck truck);
}
