package use_case.reply_to_review;

/**
 * How the reply-to-review use case reports its result.
 */
public interface ReplyToReviewOutputBoundary {

    /**
     * Presents the saved reply.
     *
     * @param output the saved reply
     */
    void prepareSuccessView(ReplyToReviewOutputData output);

    /**
     * Presents an error.
     *
     * @param errorMessage a message that can be shown to the user
     */
    void prepareFailView(String errorMessage);
}