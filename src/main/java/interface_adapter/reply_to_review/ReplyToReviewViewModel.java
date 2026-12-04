package interface_adapter.reply_to_review;

import java.util.ArrayList;
import java.util.List;

/**
 * View model for the Reply to Review view
 */
public class ReplyToReviewViewModel {
    public static final String VIEW_NAME = "reply to review";

    private final List<ReplyToReviewViewModelListener> listeners = new ArrayList<>();
    private ReplyToReviewState state = new ReplyToReviewState();

    /**
     * Returns the current state.
     *
     * @return the current state
     */
    public ReplyToReviewState getState() {
        return state;
    }

    /**
     * Replaces the current state.
     *
     * @param state the new state
     */
    public void setState(ReplyToReviewState state) {
        this.state = state;
    }

    /**
     * Registers the listener.
     *
     * @param listener the listener to be registered
     */
    public void addListener(ReplyToReviewViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the listener has changed.
     */
    public void notifyStateChanged() {
        for (ReplyToReviewViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
