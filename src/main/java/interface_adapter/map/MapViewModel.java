package interface_adapter.map;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Map View.
 */
public class MapViewModel {
    private final List<MapViewModelListener> listeners = new ArrayList<>();
    private interface_adapter.map.MapState state = new MapState();

    public MapState getState() {
        return this.state;
    }

    public void setState(MapState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state or selection changes.
     *
     * @param listener the listener to add
     */
    public void addListener(MapViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the pins or error message changed.
     */
    public void notifyStateChanged() {
        for (MapViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    /**
     * Tells every listener that the selected truck changed.
     */
    public void notifySelectionChanged() {
        for (MapViewModelListener listener : listeners) {
            listener.selectionChanged();
        }
    }
}
