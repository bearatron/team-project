package use_case.reply_to_review;

import java.time.LocalDateTime;

/**
 * The content that user submits to reply to a review.
 *
 * <p>This class does not validate its fields. The interactor checks them and
 * reports problems through its output boundary.
 */
public record ReplyToReviewInputData(String username, String truckName, String reviewerName,
                                     LocalDateTime timePosted, String replyText) {
    /**
     * Creates the input.
     *
     * @param username     the logged-in user's username
     * @param truckName    the name of the truck
     * @param reviewerName the name of the reviewer
     * @param timePosted   the time that the review was posted
     * @param replyText    the text of the reply
     *
     */
    public ReplyToReviewInputData(String username, String truckName, String reviewerName,
                                  LocalDateTime timePosted, String replyText) {
        this.username = username;
        this.truckName = truckName;
        this.reviewerName = reviewerName;
        this.timePosted = LocalDateTime.now();
        this.replyText = replyText;
    }

    public String getUsername() {
        return username;
    }

    public String getTruckName() {
        return truckName;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public LocalDateTime getTimePosted() {
        return timePosted;
    }

    public String getReplyText() {
        return replyText;
    }
}