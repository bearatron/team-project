package interface_adapter.post_review;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model for the Post a Review view.
 */
public class PostReviewViewModel {
    public static final String VIEW_NAME = "post review";

    private final List<PostReviewViewModelListener> listeners = new ArrayList<>();
    private PostReviewState state = new PostReviewState();

    public PostReviewState getState() {
        return state;
    }

    public void setState(PostReviewState state) {
        this.state = state;
    }

    /**
     * Registers a listener (the view) to be told about state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(PostReviewViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state has changed.
     */
    public void notifyStateChanged() {
        for (PostReviewViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
