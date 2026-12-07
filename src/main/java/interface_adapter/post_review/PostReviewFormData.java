package interface_adapter.post_review;

import entities.Category;

import java.util.Map;

/** Values and input constraints rendered by the review form. */
public record PostReviewFormData(String truckName, Map<Category, Integer> ratings,
                                 String text, boolean editing, int maxTextLength) {
    /** Takes a snapshot of the ratings for the form. */
    public PostReviewFormData {
        ratings = Map.copyOf(ratings);
    }
}
