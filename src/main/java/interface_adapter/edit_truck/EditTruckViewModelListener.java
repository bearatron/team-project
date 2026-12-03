package interface_adapter.edit_truck;

/**
 * Listens for changes to the EditTruckViewModel's state.
 * Implemented by EditTruckView and MapView.
 */
public interface EditTruckViewModelListener {

    /**
     * The edit truck state (editing status, pending location, messages) changed.
     */
    void editTruckStateChanged();
}
