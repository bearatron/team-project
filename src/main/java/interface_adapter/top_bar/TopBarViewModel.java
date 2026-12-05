package interface_adapter.top_bar;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Top Bar.
 */
public class TopBarViewModel {
    private final List<TopBarViewModelListener> listeners = new ArrayList<>();
    private TopBarState state = new TopBarState();

    public TopBarState getState() {
        return this.state;
    }

    public void setState(TopBarState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state or selection changes.
     *
     * @param listener the listener to add
     */
    public void addListener(TopBarViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the user account changed.
     */
    public void notifyUserChanged() {
        for (TopBarViewModelListener listener : listeners) {
            listener.userChanged();
        }
    }
}
