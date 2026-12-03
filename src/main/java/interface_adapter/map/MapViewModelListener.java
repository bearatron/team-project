package interface_adapter.map;

/**
 * Map View Model Listener.
 * Implemented by MapView.
 */
public interface MapViewModelListener {
    /**
     * The pins or error message changed.
     */
    void stateChanged();

    /**
     * The selected truck changed.
     */
    void selectionChanged();
}
