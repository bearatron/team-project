package interface_adapter.view_reviews;

/**
 * Something that wants to know when the View Reviews state changes.
 */
public interface ViewReviewsViewModelListener {

    /**
     * Called after the state has changed.
     */
    void stateChanged();
}
