package use_case.post_review;

import entities.Category;

import java.util.Map;

/** Submitted scores and optional text for one truck review. */
public record PostReviewInputData(String truckName, Map<Category, Integer> ratings,
                                  String text, boolean editing) {
    /** Creates a submission in create mode. */
    public PostReviewInputData(String truckName, Map<Category, Integer> ratings, String text) {
        this(truckName, ratings, text, false);
    }

}
