package use_case.login;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.FileAccountDataAccessObject;
import data_access.InMemoryCurrentUserDataAccessObject;
import entities.User;
import entities.UserType;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoginInteractorTest {
    @TempDir
    private Path temporaryDirectory;

    @Test
    void validCredentialsCreateTheSession() {
        final FileAccountDataAccessObject accounts = new FileAccountDataAccessObject(
                temporaryDirectory.resolve("accounts.properties"));
        final User user = new User("sam", UserType.REVIEWER);
        assertTrue(accounts.createAccount(user, "password-123"));
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new LoginInteractor(accounts, session, presenter)
                .execute(new LoginInputData("sam", "password-123"));

        assertEquals(user, session.getCurrentUser());
        assertEquals(user, presenter.output.user());
        assertNull(presenter.error);
    }

    @Test
    void invalidCredentialsDoNotCreateTheSession() {
        final FileAccountDataAccessObject accounts = new FileAccountDataAccessObject(
                temporaryDirectory.resolve("accounts.properties"));
        assertTrue(accounts.createAccount(new User("sam", UserType.REVIEWER), "password-123"));
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new LoginInteractor(accounts, session, presenter)
                .execute(new LoginInputData("sam", "incorrect"));

        assertNull(session.getCurrentUser());
        assertEquals("Invalid username or password.", presenter.error);
        assertNull(presenter.output);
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
