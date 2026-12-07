package use_case.signup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.DataBase;
import data_access.DatabaseLoginDataAccessObject;
import data_access.DatabaseSignUpDataAccessObject;
import data_access.InMemoryCurrentUserDataAccessObject;
import entities.User;
import entities.UserType;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SignUpInteractorTest {
    private static final String PASSWORD = "password-123";

    @TempDir
    private Path temporaryDirectory;

    @Test
    void createsAnAccountAndStartsTheSession() {
        final DataBase database = createDatabase("created.db");
        final SignUpDataAccessInterface accounts = new DatabaseSignUpDataAccessObject(database);
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new SignUpInteractor(accounts, session, presenter).execute(new SignUpInputData(
                "sam", "password-123", "password-123", UserType.REVIEWER));

        final User user = new User("sam", UserType.REVIEWER);
        final DatabaseLoginDataAccessObject login = new DatabaseLoginDataAccessObject(database);
        assertEquals(user, session.getCurrentUser());
        assertEquals(user, presenter.output.user());
        assertTrue(login.passwordMatches("sam", "password-123"));
        assertEquals(user, login.findUser("sam"));
        assertNull(presenter.error);
    }

    @Test
    void mismatchedPasswordsDoNotCreateAnAccount() {
        final DataBase database = createDatabase("mismatch.db");
        final SignUpDataAccessInterface accounts = new DatabaseSignUpDataAccessObject(database);
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new SignUpInteractor(accounts, session, presenter).execute(new SignUpInputData(
                "sam", "password-123", "different-password", UserType.REVIEWER));

        assertFalse(database.checkPassword("sam", "password-123"));
        assertNull(session.getCurrentUser());
        assertEquals("Passwords do not match.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void rejectsBlankUsernameBeforeSaving() {
        assertRejected(new SignUpInputData("  ", PASSWORD, PASSWORD, UserType.REVIEWER),
                SignUpInteractorTest::unexpectedSave, "Username cannot be empty.");
    }

    @Test
    void rejectsShortPasswordBeforeSaving() {
        final String shortPassword = "a".repeat(SignUpInteractor.MIN_PASSWORD_LENGTH - 1);
        assertRejected(new SignUpInputData("sam", shortPassword, shortPassword, UserType.REVIEWER),
                SignUpInteractorTest::unexpectedSave,
                "Password must be at least " + SignUpInteractor.MIN_PASSWORD_LENGTH + " characters.");
    }

    @Test
    void rejectsMissingAccountTypeBeforeSaving() {
        assertRejected(new SignUpInputData("sam", PASSWORD, PASSWORD, null),
                SignUpInteractorTest::unexpectedSave, "Choose an account type.");
    }

    @Test
    void rejectsTakenUsername() {
        final DataBase database = createDatabase("duplicate.db");
        final SignUpDataAccessInterface accounts = new DatabaseSignUpDataAccessObject(database);
        assertTrue(accounts.createAccount(new User("sam", UserType.REVIEWER), PASSWORD));
        assertRejected(new SignUpInputData("sam", PASSWORD, PASSWORD, UserType.OWNER),
                accounts, "That username is already taken.");
        assertEquals(UserType.REVIEWER, database.loadUser("sam").getUserType());
    }

    @Test
    void reportsFailedSaveWithoutStartingASession() {
        assertRejected(new SignUpInputData("sam", PASSWORD, PASSWORD, UserType.REVIEWER),
                (user, password) -> {
                    throw new IllegalStateException("Database unavailable");
                }, "Could not save the account. Please try again.");
    }

    private static void assertRejected(SignUpInputData input, SignUpDataAccessInterface accounts,
                                       String expectedMessage) {
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();
        new SignUpInteractor(accounts, session, presenter).execute(input);

        assertNull(session.getCurrentUser());
        assertNull(presenter.output);
        assertEquals(expectedMessage, presenter.error);
    }

    private static boolean unexpectedSave(User user, String password) {
        throw new AssertionError("Invalid input must be rejected before storage");
    }

    private DataBase createDatabase(String fileName) {
        final DataBase database = new DataBase(temporaryDirectory.resolve(fileName).toString());
        database.initialize();
        return database;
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
