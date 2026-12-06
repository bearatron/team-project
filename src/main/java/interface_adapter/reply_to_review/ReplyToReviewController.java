package interface_adapter.reply_to_review;

import use_case.reply_to_review.ReplyToReviewInputBoundary;
import use_case.reply_to_review.ReplyToReviewInputData;

import java.time.LocalDateTime;

/**
 * Passes what the user chose on the screen to the reply-to-review use case.
 */
public class ReplyToReviewController {
    private final ReplyToReviewInputBoundary interactor;

    /**
     * Initializes the controller.
     *
     * @param interactor the use case that is called
     */
    public ReplyToReviewController(ReplyToReviewInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Runs the reply to review use case with what the user entered.
     *
     * @param username the username
     * @param truckName the name of the truck
     * @param reviewerName the name of the reviewer
     * @param timePosted the time that the review was posted
     * @param replyText the text of the review
     */
    public void execute(String username, String truckName, String reviewerName,
                        LocalDateTime timePosted, String replyText) {
        interactor.execute(new ReplyToReviewInputData(
                username, truckName, reviewerName, timePosted, replyText));
    }
}
