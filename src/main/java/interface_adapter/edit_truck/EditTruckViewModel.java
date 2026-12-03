package interface_adapter.edit_truck;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Edit Truck View.
 */
public class EditTruckViewModel {
    public static final String VIEW_NAME = "edit truck";

    private final List<EditTruckViewModelListener> listeners = new ArrayList<>();
    private EditTruckState state = new EditTruckState();

    public EditTruckState getState() {
        return state;
    }

    public void setState(EditTruckState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(EditTruckViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the edit truck state changed.
     */
    public void notifyStateChanged() {
        for (EditTruckViewModelListener listener : listeners) {
            listener.editTruckStateChanged();
        }
    }
}
