package interface_adapter.truck_list;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the truck list in the browse view.
 */
public class TruckListViewModel {

    private final List<TruckListViewModelListener> listeners = new ArrayList<>();

    private TruckListState state = new TruckListState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public TruckListState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(TruckListState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(TruckListViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (TruckListViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
