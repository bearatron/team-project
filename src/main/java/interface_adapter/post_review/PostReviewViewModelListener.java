package interface_adapter.post_review;

/**
 * Listens for changes to the Post a Review view model.
 */
public interface PostReviewViewModelListener {

    /**
     * The post review state was updated.
     */
    void stateChanged();
}
