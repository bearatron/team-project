package interface_adapter.post_review;

/** Message shown after submitting a review. */
public class PostReviewState {
    private String message;
    private boolean error;

    /**
     * Returns the message shown to the user.
     *
     * @return current message, or {@code null}
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the message shown to the user.
     *
     * @param message new message
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Returns whether the message represents an error.
     *
     * @return {@code true} for errors
     */
    public boolean isError() {
        return error;
    }

    /**
     * Sets whether the message represents an error.
     *
     * @param error whether the message is an error
     */
    public void setError(boolean error) {
        this.error = error;
    }
}
