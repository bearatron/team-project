package interface_adapter.post_review;

/** A view that updates when a review result is presented. */
public interface PostReviewViewModelListener {
    /** Called after the review state changes. */
    void stateChanged();
}
