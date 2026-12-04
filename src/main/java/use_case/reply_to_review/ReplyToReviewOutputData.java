package use_case.reply_to_review;

import java.time.LocalDateTime;

/**
 * The reply that was saved on a review.
 */
public class ReplyToReviewOutputData {
    private final String reviewId;
    private final String replyText;
    private final LocalDateTime timestamp;

    /**
     * Creates the result.
     *
     * @param reviewId the identifier of the review that was replied to
     * @param replyText the text of the saved reply
     * @param timestamp when the reply was posted
     */
    public ReplyToReviewOutputData(String reviewId, String replyText, LocalDateTime timestamp) {
        this.reviewId = reviewId;
        this.replyText = replyText;
        this.timestamp = timestamp;
    }

    public String getReviewId() {
        return reviewId;
    }

    public String getReplyText() {
        return replyText;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}