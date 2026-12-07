package interface_adapter.post_review;

import use_case.post_review.PostReviewDraft;

/** Initial values for the form or feedback from a review action. */
public class PostReviewState {
    private PostReviewDraft draft;
    private String message;
    private boolean error;

    /**
     * Returns the initial values, if the result opens the review form.
     *
     * @return form values or {@code null}
     */
    public PostReviewDraft getDraft() {
        return draft;
    }

    /**
     * Sets the initial form values.
     *
     * @param draft blank or prefilled form values
     */
    public void setDraft(PostReviewDraft draft) {
        this.draft = draft;
    }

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
