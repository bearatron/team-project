package use_case.reply_to_review;

/**
 * The entry point to the reply-to-review use case.
 */
public interface ReplyToReviewInputBoundary {

    /**
     * Saves an owner's reply on a review and reports the result through the
     * output boundary, either as the saved reply or as an error message.
     *
     * @param input the user, the review and the reply text
     */
    void execute(ReplyToReviewInputData input);
}