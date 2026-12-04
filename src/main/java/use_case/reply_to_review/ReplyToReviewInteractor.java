package use_case.reply_to_review;

import entities.FoodTruck;
import entities.Reply;
import entities.Review;
import entities.User;
import entities.UserType;
import java.time.LocalDateTime;
import org.apache.commons.lang3.StringUtils;

/**
 * Allows an owner to reply to a review on their own truck.
 */
public class ReplyToReviewInteractor implements ReplyToReviewInputBoundary {
    private final ReplyToReviewDataAccessInterface dataAccess;
    private final ReplyToReviewViewOutputBoundary presenter;

    /**
     * Initializes the use case.
     *
     * @param dataAccess where users, trucks and reviews are loaded from
     * @param presenter where results and errors are sent
     */
    public ReplyToReviewInteractor(ReplyToReviewDataAccessInterface dataAccess,
                                   ReplyToReviewViewOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ReplyToReviewInputData input) {
        final User user = dataAccess.getUser(input.username());
        if (user == null || user.getUserType() != UserType.OWNER) {
            presenter.prepareFailView("Only owners can reply to reviews.");
            return;
        }

        final String text = StringUtils.trimToEmpty(input.replyText());
        if (text.isEmpty()) {
            presenter.prepareFailView("The reply cannot be empty.");
            return;
        }
        if (text.length() > Reply.MAX_REPLY_TEXT_LENGTH) {
            presenter.prepareFailView("The reply cannot be longer than "
                    + Reply.MAX_REPLY_TEXT_LENGTH + " characters.");
            return;
        }

        final FoodTruck truck = dataAccess.getTruckByName(input.getTruckName());
        final Review review = findReview(truck, input.getReviewerName(), input.getTimePosted());
        if (review == null) {
            presenter.prepareFailView("That review does not exist.");
            return;
        }

        final FoodTruck ownTruck = dataAccess.getTruckByOwner(user.getUserName());
        if (ownTruck == null || !ownTruck.getName().equals(truck.getName())) {
            presenter.prepareFailView("You can only reply to reviews on your own truck.");
            return;
        }

        if (review.getReply() != null) {
            presenter.prepareFailView("This review already has a reply.");
            return;
        }

        final Reply reply = new Reply(text, LocalDateTime.now());
        review.setReply(reply);
        dataAccess.save(truck);
        presenter.prepareSuccessView(new ReplyToReviewOutputData(
                review.getAuthorName(), reply.getText(), reply.getTimestamp()));
    }

    private Review findReview(FoodTruck truck, String reviewerName, LocalDateTime timePosted) {
        if (truck == null) {
            return null;
        }
        for (Review candidate : truck.getReviews()) {
            if (candidate.getAuthorName().equals(reviewerName)
                    && candidate.getTimePosted().equals(timePosted)) {
                return candidate;
            }
        }
        return null;
    }
}