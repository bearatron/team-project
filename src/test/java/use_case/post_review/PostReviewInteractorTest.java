package use_case.post_review;

import data_access.InMemoryCurrentUserDataAccessObject;
import entities.Category;
import entities.Review;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostReviewInteractorTest {
    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-12-04T23:30:00Z"), ZoneId.of("UTC"));

    @Test
    void preparesABlankFormWhenOnlyAnotherReviewerHasPosted() {
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        session.setCurrentUser(new User("soham", UserType.REVIEWER));
        final InMemoryReviewDataAccess store = new InMemoryReviewDataAccess();
        store.saveReview("Campus Tacos", Review.fromInApp(new User("another", UserType.REVIEWER),
                ratings(), "Another review", List.of(), LocalDateTime.now(FIXED_CLOCK)));
        final CapturingPresenter presenter = new CapturingPresenter();

        new PostReviewInteractor(store, session, presenter, FIXED_CLOCK).openForm("Campus Tacos");

        assertEquals(new PostReviewDraft("Campus Tacos", Map.of(), null, false, 1000), presenter.draft);
        assertNull(presenter.error);
    }

    @Test
    void preparesTheReviewersOwnRatingsAndTextForEditing() {
        final User reviewer = new User("soham", UserType.REVIEWER);
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        session.setCurrentUser(reviewer);
        final InMemoryReviewDataAccess store = new InMemoryReviewDataAccess();
        store.saveReview("Campus Tacos", Review.fromInApp(reviewer,
                ratings(), "My review", List.of(), LocalDateTime.now(FIXED_CLOCK)));
        final CapturingPresenter presenter = new CapturingPresenter();

        new PostReviewInteractor(store, session, presenter, FIXED_CLOCK).openForm("Campus Tacos");

        assertEquals(new PostReviewDraft("Campus Tacos", ratings(), "My review", true, 1000), presenter.draft);
        assertNull(presenter.error);
    }

    @Test
    void rejectsGuestBeforeOpeningTheForm() {
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        final CapturingPresenter presenter = new CapturingPresenter();

        new PostReviewInteractor(new InMemoryReviewDataAccess(), session, presenter, FIXED_CLOCK)
                .openForm("Campus Tacos");

        assertNull(presenter.draft);
        assertEquals("You must be logged in as a reviewer to post a review.", presenter.error);
    }

    @Test
    void reviewerCanPostAReview() {
        final User reviewer = new User("soham", UserType.REVIEWER);
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        session.setCurrentUser(reviewer);
        final InMemoryReviewDataAccess store = new InMemoryReviewDataAccess();
        final CapturingPresenter presenter = new CapturingPresenter();
        final PostReviewInteractor interactor = new PostReviewInteractor(store, session,
                presenter, FIXED_CLOCK);

        interactor.execute(new PostReviewInputData("Campus Tacos", ratings(),
                "  Great lunch  "));

        assertEquals(1, store.reviews.size());
        assertEquals("Great lunch", store.reviews.getFirst().getText());
        assertTrue(store.reviews.getFirst().isAuthoredBy(reviewer));
        assertEquals(LocalDateTime.of(2026, 12, 4, 23, 30),
                store.reviews.getFirst().getTimePosted());
        assertNotNull(presenter.success);
        assertFalse(presenter.success.updated());
        assertNull(presenter.error);
    }

    @Test
    void guestAndTruckOwnerCannotPostReviews() {
        for (UserType type : List.of(UserType.OWNER, UserType.REVIEWER)) {
            final InMemoryCurrentUserDataAccessObject session =
                    new InMemoryCurrentUserDataAccessObject();
            if (type == UserType.OWNER) {
                session.setCurrentUser(new User("owner", type));
            }
            final CapturingPresenter presenter = new CapturingPresenter();
            new PostReviewInteractor(new InMemoryReviewDataAccess(), session, presenter,
                    FIXED_CLOCK).execute(new PostReviewInputData("Campus Tacos", ratings(), ""));

            assertNotNull(presenter.error);
            assertNull(presenter.success);
        }
    }

    @Test
    void reviewerCanEditTheirSavedReview() {
        final User reviewer = new User("soham", UserType.REVIEWER);
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        session.setCurrentUser(reviewer);
        final InMemoryReviewDataAccess store = new InMemoryReviewDataAccess();
        final LocalDateTime originalTime = LocalDateTime.of(2026, 12, 1, 10, 0);
        store.saveReview("Campus Tacos", Review.fromInApp(reviewer, ratings(), "First",
                List.of(), originalTime));
        final CapturingPresenter presenter = new CapturingPresenter();
        final PostReviewInteractor interactor = new PostReviewInteractor(store, session,
                presenter, FIXED_CLOCK);

        interactor.execute(new PostReviewInputData("Campus Tacos", changedRatings(),
                "Updated", true));

        assertEquals(1, store.reviews.size());
        assertEquals("Updated", store.reviews.getFirst().getText());
        assertEquals(5, store.reviews.getFirst().getRating(Category.OVERALL));
        assertEquals(originalTime, store.reviews.getFirst().getTimePosted());
        assertNotNull(presenter.success);
        assertTrue(presenter.success.updated());
    }

    @Test
    void reviewerCannotPostTwiceForTheSameTruck() {
        final User reviewer = new User("soham", UserType.REVIEWER);
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        session.setCurrentUser(reviewer);
        final InMemoryReviewDataAccess store = new InMemoryReviewDataAccess();
        store.saveReview("Campus Tacos", Review.fromInApp(reviewer, ratings(), "Existing",
                List.of(), LocalDateTime.now(FIXED_CLOCK)));
        final CapturingPresenter presenter = new CapturingPresenter();

        new PostReviewInteractor(store, session, presenter, FIXED_CLOCK)
                .execute(new PostReviewInputData("Campus Tacos", ratings(), "Duplicate"));

        assertEquals(1, store.reviews.size());
        assertTrue(presenter.error.contains("already reviewed"));
        assertNull(presenter.success);
    }

    @Test
    void reviewLookupFailureIsPresentedWithoutSaving() {
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        session.setCurrentUser(new User("soham", UserType.REVIEWER));
        final InMemoryReviewDataAccess store = new InMemoryReviewDataAccess();
        store.failReads = true;
        final CapturingPresenter presenter = new CapturingPresenter();

        new PostReviewInteractor(store, session, presenter, FIXED_CLOCK)
                .execute(new PostReviewInputData("Campus Tacos", ratings(), "New"));

        assertTrue(presenter.error.contains("could not be loaded"));
        assertTrue(store.reviews.isEmpty());
        assertNull(presenter.success);
    }

    private static Map<Category, Integer> ratings() {
        return Map.of(Category.OVERALL, 4, Category.SERVICE, 4,
                Category.FOOD_QUALITY, 5, Category.VALUE_FOR_MONEY, 3);
    }

    private static Map<Category, Integer> changedRatings() {
        return Map.of(Category.OVERALL, 5, Category.SERVICE, 4,
                Category.FOOD_QUALITY, 5, Category.VALUE_FOR_MONEY, 4);
    }

    private static final class InMemoryReviewDataAccess implements PostReviewDataAccessInterface {
        private final List<Review> reviews = new ArrayList<>();
        private boolean failReads;

        @Override
        public List<Review> findReviews(String truckName) {
            if (failReads) {
                throw new IllegalStateException("test read failure");
            }
            return List.copyOf(reviews);
        }

        @Override
        public void saveReview(String truckName, Review review) {
            reviews.add(review);
        }

        @Override
        public void updateReview(String truckName, Review review) {
            reviews.removeIf(saved -> saved.isAuthoredBy(review.getAuthor()));
            reviews.add(review);
        }
    }

    private static final class CapturingPresenter implements PostReviewOutputBoundary {
        private PostReviewDraft draft;
        private PostReviewOutputData success;
        private String error;

        @Override
        public void prepareForm(PostReviewDraft formData) {
            draft = formData;
        }

        @Override
        public void prepareSuccessView(PostReviewOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
