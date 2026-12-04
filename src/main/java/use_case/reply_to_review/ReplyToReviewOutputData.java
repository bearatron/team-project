package use_case.reply_to_review;

import java.time.LocalDateTime;

/**
 * The reply that was saved on a review.
 */
public class ReplyToReviewOutputData {
    private final String reviewerName;
    private final String replyText;
    private final LocalDateTime timestamp;

    /**
     * Creates the result.
     *
     * @param reviewerName the name of the reviewer
     * @param replyText the text of the saved reply
     * @param timestamp when the reply was posted
     */
    public ReplyToReviewOutputData(String reviewerName, String replyText, LocalDateTime timestamp) {
        this.reviewerName = reviewerName;
        this.replyText = replyText;
        this.timestamp = timestamp;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public String getReplyText() {
        return replyText;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}