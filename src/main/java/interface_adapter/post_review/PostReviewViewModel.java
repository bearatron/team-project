package interface_adapter.post_review;

import java.util.ArrayList;
import java.util.List;

/** Holds state for the post-review Swing card. */
public class PostReviewViewModel {
    public static final String VIEW_NAME = "post review";

    private final List<PostReviewViewModelListener> listeners = new ArrayList<>();
    private PostReviewState state = new PostReviewState();

    /**
     * Returns current state.
     *
     * @return review view state
     */
    public PostReviewState getState() {
        return state;
    }

    /**
     * Replaces current state.
     *
     * @param newState replacement state
     */
    public void setState(PostReviewState newState) {
        state = newState;
    }

    /**
     * Registers a listener.
     *
     * @param listener listener to notify
     */
    public void addListener(PostReviewViewModelListener listener) {
        listeners.add(listener);
    }

    /** Notifies views that the state has changed. */
    public void notifyStateChanged() {
        for (PostReviewViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
