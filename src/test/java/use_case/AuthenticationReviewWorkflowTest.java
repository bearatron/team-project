package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.FileAccountDataAccessObject;
import data_access.FileReviewDataAccessObject;
import data_access.InMemoryCurrentUserDataAccessObject;
import entities.Category;
import entities.Review;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.login.LoginInputData;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.post_review.PostReviewInputData;
import use_case.post_review.PostReviewInteractor;
import use_case.post_review.PostReviewOutputBoundary;
import use_case.post_review.PostReviewOutputData;
import use_case.signup.SignUpInputData;
import use_case.signup.SignUpInteractor;
import use_case.signup.SignUpOutputBoundary;
import use_case.signup.SignUpOutputData;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.Map;

class AuthenticationReviewWorkflowTest {
    private static final Instant POSTED_AT = Instant.parse("2026-12-01T16:30:00Z");

    @TempDir
    Path temporaryDirectory;

    @Test
    void accountAndReviewSurviveAProcessRestart() {
        final Path accountPath = temporaryDirectory.resolve("accounts.properties");
        final Path reviewPath = temporaryDirectory.resolve("reviews.properties");
        final FileAccountDataAccessObject accounts = new FileAccountDataAccessObject(accountPath);
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingSignUpPresenter signUpPresenter = new RecordingSignUpPresenter();

        new SignUpInteractor(accounts, session, signUpPresenter).execute(new SignUpInputData(
                "sam", "password-123", "password-123", UserType.REVIEWER,
                "", "", "", "", "", ""));

        assertNull(signUpPresenter.error);
        assertEquals(new User("sam", UserType.REVIEWER), session.getCurrentUser());

        final RecordingReviewPresenter reviewPresenter = new RecordingReviewPresenter();
        final PostReviewInteractor postReview = new PostReviewInteractor(
                new FileReviewDataAccessObject(reviewPath), session, reviewPresenter,
                Clock.fixed(POSTED_AT, ZoneOffset.UTC));
        postReview.execute(new PostReviewInputData("Campus Tacos", allRatings(4), "Great lunch"));

        assertNull(reviewPresenter.error);
        assertEquals("Campus Tacos", reviewPresenter.output.truckName());

        final FileAccountDataAccessObject reopenedAccounts =
                new FileAccountDataAccessObject(accountPath);
        final InMemoryCurrentUserDataAccessObject reopenedSession =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingLoginPresenter loginPresenter = new RecordingLoginPresenter();
        new LoginInteractor(reopenedAccounts, reopenedSession, loginPresenter)
                .execute(new LoginInputData("sam", "password-123"));

        assertNull(loginPresenter.error);
        assertEquals(new User("sam", UserType.REVIEWER), reopenedSession.getCurrentUser());
        final Review savedReview = new FileReviewDataAccessObject(reviewPath)
                .findReviews("Campus Tacos").get(0);
        assertEquals("sam", savedReview.getAuthorName());
        assertEquals("Great lunch", savedReview.getText());
        assertEquals(allRatings(4), savedReview.getRatings());
        assertEquals(POSTED_AT.atZone(ZoneOffset.UTC).toLocalDateTime(),
                savedReview.getTimePosted());

        new LogoutInteractor(reopenedSession, new RecordingLogoutPresenter()).execute();
        assertNull(reopenedSession.getCurrentUser());
    }

    @Test
    void failedCredentialsUseTheSameMessageAndDoNotCreateASession() {
        final FileAccountDataAccessObject accounts = new FileAccountDataAccessObject(
                temporaryDirectory.resolve("accounts.properties"));
        accounts.createAccount(new User("sam", UserType.REVIEWER),
                "password-123", null, null, null);
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingLoginPresenter presenter = new RecordingLoginPresenter();

        new LoginInteractor(accounts, session, presenter)
                .execute(new LoginInputData("sam", "incorrect"));
        final String wrongPasswordMessage = presenter.error;
        new LoginInteractor(accounts, session, presenter)
                .execute(new LoginInputData("unknown", "incorrect"));

        assertEquals(wrongPasswordMessage, presenter.error);
        assertEquals("Invalid username or password.", presenter.error);
        assertNull(session.getCurrentUser());
    }

    @Test
    void ownerSignupPersistsAccountAndTruckRegistration() {
        final Path accountPath = temporaryDirectory.resolve("owner-accounts.properties");
        final FileAccountDataAccessObject accounts = new FileAccountDataAccessObject(accountPath);
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingSignUpPresenter presenter = new RecordingSignUpPresenter();

        new SignUpInteractor(accounts, session, presenter).execute(new SignUpInputData(
                "owner", "password-123", "password-123", UserType.OWNER,
                "Campus Tacos", "Mexican, Tacos", "3.50", "12.00",
                "43.6629", "-79.3957"));

        assertNull(presenter.error);
        assertEquals("Campus Tacos", presenter.output.truckName());
        final FileAccountDataAccessObject reopened = new FileAccountDataAccessObject(accountPath);
        assertEquals(new User("owner", UserType.OWNER), reopened.findUser("owner"));
        assertTrue(reopened.passwordMatches("owner", "password-123"));
    }

    private static Map<Category, Integer> allRatings(int score) {
        final EnumMap<Category, Integer> ratings = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            ratings.put(category, score);
        }
        return ratings;
    }

    private static final class RecordingSignUpPresenter implements SignUpOutputBoundary {
        private SignUpOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(SignUpOutputData outputData) {
            output = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private static final class RecordingLoginPresenter implements LoginOutputBoundary {
        private LoginOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(LoginOutputData outputData) {
            output = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private static final class RecordingReviewPresenter implements PostReviewOutputBoundary {
        private PostReviewOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(PostReviewOutputData outputData) {
            output = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private static final class RecordingLogoutPresenter implements LogoutOutputBoundary {
        @Override
        public void prepareSuccessView() {
            // The session is asserted in the test after this callback.
        }
    }
}
