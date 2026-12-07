package use_case.post_review;

import entities.Category;

import java.util.Map;

/**
 * The review form's initial values for a single truck.
 *
 * @param truckName the truck being reviewed
 * @param ratings saved ratings, or an empty map for a new review
 * @param text saved review text, if present
 * @param editing whether an existing review will be updated
 * @param maxTextLength the maximum allowed review text length
 */
public record PostReviewDraft(String truckName, Map<Category, Integer> ratings,
                              String text, boolean editing, int maxTextLength) {
    /** Copies the ratings so the form cannot change the saved review directly. */
    public PostReviewDraft {
        ratings = Map.copyOf(ratings);
    }
}
