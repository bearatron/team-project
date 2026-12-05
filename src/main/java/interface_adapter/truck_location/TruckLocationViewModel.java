package interface_adapter.truck_location;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the owner's truck location. Both the Location section of
 * the Edit my truck screen and the map listen to it.
 */
public class TruckLocationViewModel {

    private final List<TruckLocationViewModelListener> listeners = new ArrayList<>();

    private TruckLocationState state = new TruckLocationState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public TruckLocationState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(TruckLocationState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(TruckLocationViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (TruckLocationViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
