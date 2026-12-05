package interface_adapter.truck_location;

/**
 * Listens for changes to the Truck Location View Model's state.
 * Implemented by LocationFormView; MapView registers a lambda.
 */
public interface TruckLocationViewModelListener {

    /**
     * The truck location state (editing, pin position or messages) changed.
     */
    void stateChanged();
}
