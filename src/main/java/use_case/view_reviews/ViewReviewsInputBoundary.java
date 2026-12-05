package use_case.view_reviews;

/** Loads reviews for the selected browse list. */
public interface ViewReviewsInputBoundary {
    /** Loads current saved reviews. */
    void execute(ViewReviewsInputData inputData);
}
