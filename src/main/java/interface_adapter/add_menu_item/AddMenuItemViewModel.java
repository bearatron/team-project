package interface_adapter.add_menu_item;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model for the Add Menu Item view.
 */
public class AddMenuItemViewModel {

    public static final String VIEW_NAME = "add menu item";
    private final List<AddMenuItemViewModelListener> listeners = new ArrayList<>();
    private AddMenuItemState state = new AddMenuItemState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public AddMenuItemState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(AddMenuItemState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be told about state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(AddMenuItemViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state has changed.
     */
    public void notifyStateChanged() {
        for (AddMenuItemViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}