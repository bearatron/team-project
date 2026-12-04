package interface_adapter.cuisine_form;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Cuisine Form View.
 */
public class CuisineFormViewModel {

    public static final String VIEW_NAME = "cuisine form";

    private final List<CuisineFormViewModelListener> listeners = new ArrayList<>();

    private CuisineFormState state = new CuisineFormState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public CuisineFormState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(CuisineFormState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(CuisineFormViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (CuisineFormViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
