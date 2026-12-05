package interface_adapter.reviews;

import java.util.ArrayList;
import java.util.List;

/** Stores review browser state and notifies its view. */
public class ReviewBrowserViewModel {
    public static final String VIEW_NAME = "reviews";
    private final List<ReviewBrowserViewModelListener> listeners = new ArrayList<>();
    private ReviewBrowserState state = new ReviewBrowserState();

    /** Returns current state. */
    public ReviewBrowserState getState() {
        return state;
    }

    /** Replaces current state. */
    public void setState(ReviewBrowserState newState) {
        state = newState;
    }

    /** Registers a view listener. */
    public void addListener(ReviewBrowserViewModelListener listener) {
        listeners.add(listener);
    }

    /** Notifies views of loaded data. */
    public void notifyStateChanged() {
        for (ReviewBrowserViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
