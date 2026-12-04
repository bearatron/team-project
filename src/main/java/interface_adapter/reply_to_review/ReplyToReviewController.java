package interface_adapter.reply_to_review;

import java.time.LocalDateTime;
import use_case.reply_to_review.ReplyToReviewInputBoundary;
import use_case.reply_to_review.ReplyToReviewInputData;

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


    public void execute(String username, String truckName, String reviewerName, LocalDateTime timePosted,
                        String replyText) {
        interactor.execute(new ReplyToReviewInputData(
                username, truckName, reviewerName, timePosted, replyText));
    }
}
