package interface_adapter.review_summary;

/**
 * Listens for changes to the ReviewSummaryViewModel's state.
 */
public interface ReviewSummaryViewModelListener {
    /**
     * Called when the view model's state has changed.
     */
    void stateChanged();
}


