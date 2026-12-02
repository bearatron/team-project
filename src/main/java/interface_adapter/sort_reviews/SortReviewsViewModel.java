package interface_adapter.sort_reviews;

import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds the state of the sort reviews screen and tells the listener when it changes.
 */
public class SortReviewsViewModel {
    public static final String VIEW_NAME = "sort reviews";

    private final List<SortReviewsViewModelListener> listeners = new ArrayList<>();
    private SortReviewsState state = new SortReviewsState(new ArrayList<>(), null);

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public SortReviewsState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(SortReviewsState state) {
        this.state = state;
    }
    /**
     * Registers a listener that is notified whenever the state changes.
     *
     * @param listener the listener to add
     */

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        listeners.add((SortReviewsViewModelListener) listener);
    }
    /**
     * Notifies each listener that the state has changed.
     */

    public void notifyStateChanged() {
        for (SortReviewsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}