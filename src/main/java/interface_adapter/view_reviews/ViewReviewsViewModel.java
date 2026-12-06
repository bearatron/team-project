package interface_adapter.view_reviews;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the state of the View Reviews screen and tells the listeners when it changes.
 */
public class ViewReviewsViewModel {
    public static final String VIEW_NAME = "view reviews";

    private final List<ViewReviewsViewModelListener> listeners = new ArrayList<>();
    private ViewReviewsState state = new ViewReviewsState("", new ArrayList<>(), null);

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public ViewReviewsState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(ViewReviewsState state) {
        this.state = state;
    }

    /**
     * Registers a listener that is notified whenever the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(ViewReviewsViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies each listener that the state has changed.
     */
    public void notifyStateChanged() {
        for (ViewReviewsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
