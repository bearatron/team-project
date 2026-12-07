package interface_adapter.reply_to_review;

/**
 * Something that wants to know when the Reply to Review state changes.
 */
public interface ReplyToReviewViewModelListener {

    /**
     * Called after the state has changed.
     */
    void stateChanged();
}