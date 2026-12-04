package interface_adapter.reply_to_review;

/**
 * Has the reply screen show either an error or success message.
 */
public class ReplyToReviewState {
    private String errorMessage;
    private String successMessage;

    /**
     * Returns the message to be shown.
     *
     * @return the message to be shown
     */

    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error to show.
     *
     * @param errorMessage the error message, or {@code null} for none
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Returns the success message to show.
     *
     * @return the success message, or {@code null} if there is none
     */
    public String getSuccessMessage() {
        return successMessage;
    }

    /**
     * Sets the success message to show.
     *
     * @param successMessage the success message, or {@code null} for none
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }
}