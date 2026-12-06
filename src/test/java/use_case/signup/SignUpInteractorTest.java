package use_case.signup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.DataBase;
import data_access.DatabaseLoginDataAccessObject;
import data_access.InMemoryCurrentUserDataAccessObject;
import entities.User;
import entities.UserType;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SignUpInteractorTest {
    @TempDir
    private Path temporaryDirectory;

    @Test
    void createsAnAccountAndStartsTheSession() {
        final DatabaseLoginDataAccessObject accounts = createAccounts("created.db");
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new SignUpInteractor(accounts, session, presenter).execute(new SignUpInputData(
                "sam", "password-123", "password-123", UserType.REVIEWER));

        final User user = new User("sam", UserType.REVIEWER);
        assertEquals(user, session.getCurrentUser());
        assertEquals(user, presenter.output.user());
        assertTrue(accounts.passwordMatches("sam", "password-123"));
        assertEquals(user, accounts.findUser("sam"));
        assertNull(presenter.error);
    }

    @Test
    void mismatchedPasswordsDoNotCreateAnAccount() {
        final DatabaseLoginDataAccessObject accounts = createAccounts("mismatch.db");
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new SignUpInteractor(accounts, session, presenter).execute(new SignUpInputData(
                "sam", "password-123", "different-password", UserType.REVIEWER));

        assertFalse(accounts.passwordMatches("sam", "password-123"));
        assertNull(session.getCurrentUser());
        assertEquals("Passwords do not match.", presenter.error);
        assertNull(presenter.output);
    }

    private DatabaseLoginDataAccessObject createAccounts(String fileName) {
        final DataBase database = new DataBase(temporaryDirectory.resolve(fileName).toString());
        database.initialize();
        return new DatabaseLoginDataAccessObject(database);
    }

    private static final class RecordingPresenter implements SignUpOutputBoundary {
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
}
