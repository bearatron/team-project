package use_case.post_review;

import entities.Category;

import java.awt.Image;
import java.util.List;
import java.util.Map;

/** Submitted scores and optional text for one truck review. */
public record PostReviewInputData(String truckName, Map<Category, Integer> ratings,
                                  String text, List<Image> photos, boolean editing) {
    /** Creates a submission without photos in create mode. */
    public PostReviewInputData(String truckName, Map<Category, Integer> ratings, String text) {
        this(truckName, ratings, text, List.of(), false);
    }

    /** Creates a submission with photos in create mode. */
    public PostReviewInputData(String truckName, Map<Category, Integer> ratings,
                               String text, List<Image> photos) {
        this(truckName, ratings, text, photos, false);
    }

    /** Copies the photo list to prevent callers from changing a pending submission. */
    public PostReviewInputData {
        photos = photos == null ? List.of() : List.copyOf(photos);
    }
}
