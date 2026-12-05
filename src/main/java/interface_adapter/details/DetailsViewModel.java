package interface_adapter.details;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Details View.
 */
public class DetailsViewModel {
    private final List<DetailsViewModelListener> listeners = new ArrayList<>();
    private DetailsState state = new DetailsState();

    public DetailsState getState() {
        return this.state;
    }

    public void setState(DetailsState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(DetailsViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the details state changed.
     */
    public void notifyStateChanged() {
        for (DetailsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
