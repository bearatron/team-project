package interface_adapter.remove_menu_item;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Remove Menu Item View.
 */
public class RemoveMenuItemViewModel {

    public static final String VIEW_NAME = "remove menu item";

    private final List<RemoveMenuItemViewModelListener> listeners = new ArrayList<>();

    private RemoveMenuItemState state = new RemoveMenuItemState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public RemoveMenuItemState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(RemoveMenuItemState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(RemoveMenuItemViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all registered listeners that the state has changed.
     */
    public void notifyStateChanged() {
        for (RemoveMenuItemViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
