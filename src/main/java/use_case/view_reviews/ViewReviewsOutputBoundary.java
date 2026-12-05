package use_case.view_reviews;

/** Presents the loaded reviews or a storage error. */
public interface ViewReviewsOutputBoundary {
    /** Presents loaded reviews. */
    void prepareSuccessView(ViewReviewsOutputData outputData);

    /** Presents a load failure. */
    void prepareFailView(String message);
}
