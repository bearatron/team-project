package interface_adapter.review_summary;

import interface_adapter.add_menu_item.AddMenuItemState;
import interface_adapter.add_menu_item.AddMenuItemViewModelListener;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model for the Review Summary view.
 */
public class ReviewSummaryViewModel {
    public static final String VIEW_NAME = "review summary";

    private final List<ReviewSummaryViewModelListener> listeners = new ArrayList<>();
    private ReviewSummaryState state = new ReviewSummaryState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public ReviewSummaryState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(ReviewSummaryState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be told about state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(ReviewSummaryViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state has changed.
     */
    public void notifyStateChanged() {
        for (ReviewSummaryViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
