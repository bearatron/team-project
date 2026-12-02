package use_case.reply_to_review;

/**
 * The content that user submits to reply to a review.
 *
 * <p>This class does not validate its fields. The interactor checks them and
 * reports problems through its output boundary.
 */
public class ReplyToReviewInputData {
    private final String username;
    private final String reviewId;
    private final String replyText;

    /**
     * Creates the input.
     *
     * @param username  the logged-in user's username
     * @param reviewId  the identifier of the review being replied to
     * @param replyText the text of the reply
     */
    public ReplyToReviewInputData(String username, String reviewId, String replyText) {
        this.username = username;
        this.reviewId = reviewId;
        this.replyText = replyText;
    }

    public String getUsername() {
        return username;
    }

    public String getReviewId() {
        return reviewId;
    }

    public String getReplyText() {
        return replyText;
    }
}