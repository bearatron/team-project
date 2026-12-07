package interface_adapter.truck_details;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for a truck's page in the browse view.
 */
public class TruckDetailsViewModel {

    private final List<TruckDetailsViewModelListener> listeners = new ArrayList<>();

    private TruckDetailsState state = new TruckDetailsState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public TruckDetailsState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(TruckDetailsState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(TruckDetailsViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (TruckDetailsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
