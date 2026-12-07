package use_case.signup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.DataBase;
import data_access.DatabaseLoginDataAccessObject;
import data_access.DatabaseSignUpDataAccessObject;
import data_access.InMemoryCurrentUserDataAccessObject;
import entities.FoodTruck;
import entities.Location;
import entities.User;
import entities.UserType;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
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
                "sam", PASSWORD, PASSWORD, UserType.REVIEWER, ""));

        final User user = new User("sam", UserType.REVIEWER);
        final DatabaseLoginDataAccessObject login = new DatabaseLoginDataAccessObject(database);
        assertEquals(user, session.getCurrentUser());
        assertEquals(user, presenter.output.user());
        assertTrue(login.passwordMatches("sam", "password-123"));
        assertEquals(user, login.findUser("sam"));
        assertNull(presenter.error);
        assertTrue(database.loadAllTrucks().isEmpty());
    }

    @Test
    void savesAnOwnerAndTheirTruckTogether() {
        final String fileName = "owner-signup.db";
        final DataBase database = createDatabase(fileName);
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();
        new SignUpInteractor(new DatabaseSignUpDataAccessObject(database), session, presenter)
                .execute(new SignUpInputData("sam", PASSWORD, PASSWORD, UserType.OWNER, "  Taco Town  "));

        final User owner = new User("sam", UserType.OWNER);
        assertEquals(owner, session.getCurrentUser());
        assertEquals(owner, presenter.output.user());
        final DataBase reopened = new DataBase(temporaryDirectory.resolve(fileName).toString());
        assertTrue(reopened.checkPassword("sam", PASSWORD));
        assertEquals("Taco Town", reopened.getTruckByOwner(owner).getName());
        assertEquals(new Location(43.6629, -79.3957), reopened.getTruckByOwner(owner).getLocation());
        assertEquals(1, reopened.loadAllTrucks().size());
    }

    @Test
    void rejectsBlankTruckNamesBeforeSavingAnOwner() {
        assertRejected(new SignUpInputData("sam", PASSWORD, PASSWORD, UserType.OWNER, "  "),
                SignUpInteractorTest::unexpectedSave, "Truck name cannot be empty.");
    }

    @Test
    void storageUsesTheTruckLocationSuppliedByTheRequester() {
        final DataBase database = createDatabase("specified-truck-location.db");
        final SignUpDataAccessInterface accounts = new DatabaseSignUpDataAccessObject(database);
        final User owner = new User("sam", UserType.OWNER);
        final Location location = new Location(43.66, -79.39);

        assertEquals(SignUpResult.CREATED, accounts.createAccount(owner, PASSWORD,
                new OwnerTruckRegistration("Taco Town", location)));

        assertEquals(location, database.getTruckByOwner(owner).getLocation());
    }

    @Test
    void rejectsDuplicateTruckNamesWithoutSavingTheNewOwner() {
        final DataBase database = createDatabase("duplicate-truck.db");
        final User owner = new User("existing-owner", UserType.OWNER);
        final FoodTruck truck = new FoodTruck("Taco Town", Location.CAMPUS_CENTER, List.of("Mexican"), List.of());
        assertTrue(database.newUser(owner, PASSWORD));
        assertTrue(database.saveFoodTruck(truck, owner));

        assertRejected(new SignUpInputData("sam", PASSWORD, PASSWORD, UserType.OWNER, " tAcO tOwN "),
                new DatabaseSignUpDataAccessObject(database), "That truck name is already taken.");

        assertNull(database.loadUser("sam"));
        assertEquals(truck, database.getTruckByOwner(owner));
    }

    @Test
    void rollsBackTheOwnerIfTheTruckInsertFails() throws SQLException {
        final String fileName = "truck-insert-failure.db";
        final DataBase database = createDatabase(fileName);
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + temporaryDirectory.resolve(fileName));
             var statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TRIGGER reject_truck BEFORE INSERT ON food_trucks
                    BEGIN SELECT RAISE(ABORT, 'Forced truck insert failure'); END
                    """);
        }

        assertRejected(new SignUpInputData("sam", PASSWORD, PASSWORD, UserType.OWNER, "Taco Town"),
                new DatabaseSignUpDataAccessObject(database), "Could not save the account. Please try again.");

        assertNull(database.loadUser("sam"));
        assertTrue(database.loadAllTrucks().isEmpty());
    }

    @Test
    void mismatchedPasswordsDoNotCreateAnAccount() {
        final DataBase database = createDatabase("mismatch.db");
        final SignUpDataAccessInterface accounts = new DatabaseSignUpDataAccessObject(database);
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new SignUpInteractor(accounts, session, presenter).execute(new SignUpInputData(
                "sam", PASSWORD, "different-password", UserType.REVIEWER, ""));

        assertFalse(database.checkPassword("sam", "password-123"));
        assertNull(session.getCurrentUser());
        assertEquals("Passwords do not match.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void rejectsBlankUsernameBeforeSaving() {
        assertRejected(new SignUpInputData("  ", PASSWORD, PASSWORD, UserType.REVIEWER, ""),
                SignUpInteractorTest::unexpectedSave, "Username cannot be empty.");
    }

    @Test
    void rejectsShortPasswordBeforeSaving() {
        final String shortPassword = "a".repeat(SignUpInteractor.MIN_PASSWORD_LENGTH - 1);
        assertRejected(new SignUpInputData("sam", shortPassword, shortPassword, UserType.REVIEWER, ""),
                SignUpInteractorTest::unexpectedSave,
                "Password must be at least " + SignUpInteractor.MIN_PASSWORD_LENGTH + " characters.");
    }

    @Test
    void rejectsMissingAccountTypeBeforeSaving() {
        assertRejected(new SignUpInputData("sam", PASSWORD, PASSWORD, null, ""),
                SignUpInteractorTest::unexpectedSave, "Choose an account type.");
    }

    @Test
    void rejectsTakenUsername() {
        final DataBase database = createDatabase("duplicate.db");
        final SignUpDataAccessInterface accounts = new DatabaseSignUpDataAccessObject(database);
        assertEquals(SignUpResult.CREATED, accounts.createAccount(new User("sam", UserType.REVIEWER), PASSWORD, null));
        assertRejected(new SignUpInputData("sam", PASSWORD, PASSWORD, UserType.OWNER, "Taco Town"),
                accounts, "That username is already taken.");
        assertEquals(UserType.REVIEWER, database.loadUser("sam").getUserType());
        assertTrue(database.loadAllTrucks().isEmpty());
    }

    @Test
    void reportsFailedSaveWithoutStartingASession() {
        assertRejected(new SignUpInputData("sam", PASSWORD, PASSWORD, UserType.REVIEWER, ""),
                (user, password, truck) -> {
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

    private static SignUpResult unexpectedSave(User user, String password, OwnerTruckRegistration truck) {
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
