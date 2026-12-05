package interface_adapter.location_form;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the owner's truck location. Both the Location section of
 * the Edit my truck screen and the map listen to it.
 */
public class LocationFormViewModel {

    private final List<LocationFormViewModelListener> listeners = new ArrayList<>();

    private LocationFormState state = new LocationFormState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public LocationFormState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(LocationFormState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(LocationFormViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (LocationFormViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
