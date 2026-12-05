package interface_adapter.manage_menu;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Manage Menu View.
 */
public class ManageMenuViewModel {

    public static final String VIEW_NAME = "manage menu";

    private final List<ManageMenuViewModelListener> listeners = new ArrayList<>();

    private ManageMenuState state = new ManageMenuState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public ManageMenuState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(ManageMenuState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(ManageMenuViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (ManageMenuViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
