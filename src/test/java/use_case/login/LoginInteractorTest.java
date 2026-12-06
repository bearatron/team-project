package use_case.login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryCurrentUserDataAccessObject;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.Test;

class LoginInteractorTest {
    private static final String PASSWORD = "password-123";

    @Test
    void validCredentialsCreateTheSession() {
        final User user = new User("sam", UserType.REVIEWER);
        final TestLoginDataAccess accounts = new TestLoginDataAccess(user, PASSWORD);
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new LoginInteractor(accounts, session, presenter)
                .execute(new LoginInputData("sam", PASSWORD));

        assertEquals(user, session.getCurrentUser());
        assertEquals(user, presenter.output.user());
        assertNull(presenter.error);
    }

    @Test
    void invalidCredentialsDoNotCreateTheSession() {
        final User user = new User("sam", UserType.REVIEWER);
        final TestLoginDataAccess accounts = new TestLoginDataAccess(user, PASSWORD);
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new LoginInteractor(accounts, session, presenter)
                .execute(new LoginInputData("sam", "incorrect"));

        assertNull(session.getCurrentUser());
        assertEquals("Invalid username or password.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void emptyUsernameIsRejectedBeforeStorageLookup() {
        final TestLoginDataAccess accounts = new TestLoginDataAccess(null, PASSWORD);
        final RecordingPresenter presenter = new RecordingPresenter();

        new LoginInteractor(accounts, new InMemoryCurrentUserDataAccessObject(), presenter)
                .execute(new LoginInputData("  ", PASSWORD));

        assertEquals("Invalid username or password.", presenter.error);
        assertEquals(0, accounts.passwordChecks);
        assertEquals(0, accounts.userLookups);
    }

    @Test
    void emptyPasswordIsRejectedBeforeStorageLookup() {
        final TestLoginDataAccess accounts = new TestLoginDataAccess(null, PASSWORD);
        final RecordingPresenter presenter = new RecordingPresenter();

        new LoginInteractor(accounts, new InMemoryCurrentUserDataAccessObject(), presenter)
                .execute(new LoginInputData("sam", ""));

        assertEquals("Invalid username or password.", presenter.error);
        assertEquals(0, accounts.passwordChecks);
        assertEquals(0, accounts.userLookups);
    }

    @Test
    void passwordMatchWithoutAnAccountDoesNotCreateTheSession() {
        final TestLoginDataAccess accounts = new TestLoginDataAccess(null, PASSWORD);
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new LoginInteractor(accounts, session, presenter)
                .execute(new LoginInputData("missing", PASSWORD));

        assertTrue(accounts.passwordMatched);
        assertEquals(1, accounts.userLookups);
        assertNull(session.getCurrentUser());
        assertEquals("Invalid username or password.", presenter.error);
        assertNull(presenter.output);
    }

    private static final class TestLoginDataAccess implements LoginDataAccessInterface {
        private final User userToReturn;
        private final String expectedPassword;
        private int passwordChecks;
        private int userLookups;
        private boolean passwordMatched;

        private TestLoginDataAccess(User userToReturn, String expectedPassword) {
            this.userToReturn = userToReturn;
            this.expectedPassword = expectedPassword;
        }

        @Override
        public User findUser(String username) {
            userLookups++;
            return userToReturn;
        }

        @Override
        public boolean passwordMatches(String username, String password) {
            passwordChecks++;
            passwordMatched = expectedPassword.equals(password);
            return passwordMatched;
        }
    }

    private static final class RecordingPresenter implements LoginOutputBoundary {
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
}
