package interface_adapter.sort_reviews;

/**
 * Knows when the Sort Reviews state changes.
 */

public interface SortReviewsViewModelListener {
    /**
     * Called after the state has changed.
     */
    void stateChanged();
}
