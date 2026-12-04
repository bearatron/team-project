package use_case.reply_to_review;

/**
 * Output boundary for the Add Menu Item use case.
 */

public interface ReplyToReviewViewOutputBoundary {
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
