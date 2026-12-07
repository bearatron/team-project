package use_case.post_review;

import entities.Category;
import entities.Review;
import entities.User;
import entities.UserType;
import use_case.current_user.CurrentUserDataAccessInterface;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Validates a reviewer submission and persists it through an output port. */
public class PostReviewInteractor implements PostReviewInputBoundary {
    private static final int MAX_REVIEW_TEXT_LENGTH = 1000;
    private static final String REVIEWER_REQUIRED = "You must be logged in as a reviewer to post a review.";
    private static final String TRUCK_REQUIRED = "Choose a food truck to review.";
    private static final String LOAD_FAILURE = "Saved reviews could not be loaded. Please try again.";

    private final PostReviewDataAccessInterface reviewDataAccess;
    private final CurrentUserDataAccessInterface currentUserDataAccess;
    private final PostReviewOutputBoundary presenter;
    private final Clock clock;

    /**
     * Creates the use case with the system clock.
     *
     * @param reviewDataAccess review persistence
     * @param currentUserDataAccess current application session
     * @param presenter output presenter
     */
    public PostReviewInteractor(PostReviewDataAccessInterface reviewDataAccess,
                                CurrentUserDataAccessInterface currentUserDataAccess,
                                PostReviewOutputBoundary presenter) {
        this(reviewDataAccess, currentUserDataAccess, presenter, Clock.systemDefaultZone());
    }

    /**
     * Creates the use case with an injected clock for deterministic tests.
     *
     * @param reviewDataAccess review persistence
     * @param currentUserDataAccess current application session
     * @param presenter output presenter
     * @param clock source for review timestamps
     */
    public PostReviewInteractor(PostReviewDataAccessInterface reviewDataAccess,
                                CurrentUserDataAccessInterface currentUserDataAccess,
                                PostReviewOutputBoundary presenter, Clock clock) {
        this.reviewDataAccess = reviewDataAccess;
        this.currentUserDataAccess = currentUserDataAccess;
        this.presenter = presenter;
        this.clock = clock;
    }

    @Override
    public void openForm(String selectedTruck) {
        final User author = currentUserDataAccess.getCurrentUser();
        final String truckName = clean(selectedTruck);
        if (author == null || author.getUserType() != UserType.REVIEWER) {
            fail(REVIEWER_REQUIRED);
        } else if (truckName.isEmpty()) {
            fail(TRUCK_REQUIRED);
        } else {
            final Review saved;
            try {
                saved = findOwnReview(truckName, author);
            } catch (RuntimeException exception) {
                fail(LOAD_FAILURE);
                return;
            }
            if (saved == null) {
                presenter.prepareForm(new PostReviewDraft(truckName, Map.of(), null, false, MAX_REVIEW_TEXT_LENGTH));
            } else {
                presenter.prepareForm(new PostReviewDraft(
                        truckName, saved.getRatings(), saved.getText(), true, MAX_REVIEW_TEXT_LENGTH));
            }
        }
    }

    @Override
    public void execute(PostReviewInputData inputData) {
        final User author = currentUserDataAccess.getCurrentUser();
        if (author == null || author.getUserType() != UserType.REVIEWER) {
            fail(REVIEWER_REQUIRED);
            return;
        }

        final String truckName = clean(inputData.truckName());
        if (truckName.isEmpty()) {
            fail(TRUCK_REQUIRED);
            return;
        }

        final Map<Category, Integer> ratings = copyRatings(inputData.ratings());
        if (ratings == null) {
            fail("Please rate every category from 1 to 5.");
            return;
        }

        final String text = clean(inputData.text());
        if (text.length() > MAX_REVIEW_TEXT_LENGTH) {
            fail("Review text cannot be longer than " + MAX_REVIEW_TEXT_LENGTH
                    + " characters.");
            return;
        }
        final String optionalText = text.isEmpty() ? null : text;

        final Review ownReview;
        try {
            ownReview = findOwnReview(truckName, author);
        } catch (RuntimeException exception) {
            fail(LOAD_FAILURE);
            return;
        }
        if (inputData.editing() && ownReview == null) {
            fail("You can only edit your own saved review.");
            return;
        }
        if (!inputData.editing() && ownReview != null) {
            fail("You have already reviewed this truck.");
            return;
        }

        final LocalDateTime posted = inputData.editing()
                ? ownReview.getTimePosted() : LocalDateTime.now(clock);
        final Review review = Review.fromInApp(author, ratings, optionalText, List.of(), posted);
        try {
            if (inputData.editing()) {
                reviewDataAccess.updateReview(truckName, review);
            } else {
                reviewDataAccess.saveReview(truckName, review);
            }
        } catch (RuntimeException exception) {
            fail("Could not save the review. Please try again.");
            return;
        }
        presenter.prepareSuccessView(new PostReviewOutputData(truckName, posted,
                inputData.editing()));
    }

    private Review findOwnReview(String truckName, User author) {
        return reviewDataAccess.findReviews(truckName).stream()
                .filter(review -> review.isAuthoredBy(author)).findFirst().orElse(null);
    }

    private static Map<Category, Integer> copyRatings(Map<Category, Integer> ratings) {
        if (ratings == null || ratings.size() != Category.values().length) {
            return null;
        }
        final EnumMap<Category, Integer> copy = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            final Integer score = ratings.get(category);
            if (score == null || score < Review.MIN_SCORE || score > Review.MAX_SCORE) {
                return null;
            }
            copy.put(category, score);
        }
        return copy;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private void fail(String message) {
        presenter.prepareFailView(message);
    }
}
