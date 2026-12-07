package use_case.signup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.DataBase;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class SignUpInteractorTest {
    private static final String PASSWORD = "password-123";

    @TempDir
    private Path temporaryDirectory;

    @Test
    void createsAnAccountAndStartsTheSession() {
        final DataBase database = createDatabase("created.db");
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new SignUpInteractor(new DatabaseSignUpDataAccessObject(database), session, presenter)
                .execute(new SignUpInputData("sam", PASSWORD, PASSWORD, UserType.REVIEWER, "Taco Town"));

        final User user = new User("sam", UserType.REVIEWER);
        assertEquals(user, session.getCurrentUser());
        assertEquals(user, presenter.output.user());
        assertTrue(database.checkPassword("sam", "password-123"));
        assertEquals(user, database.loadUser("sam"));
        assertNull(presenter.error);
        assertTrue(database.loadAllTrucks().isEmpty());
    }

    @Test
    void savesTheOwnersPreferredNameWithoutSurroundingWhitespace() {
        final DataBase database = createDatabase("named-truck.db");
        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();
        new SignUpInteractor(new DatabaseSignUpDataAccessObject(database), session, presenter)
                .execute(new SignUpInputData("new-owner", PASSWORD, PASSWORD, UserType.OWNER, "  Taco Town  "));

        final User owner = new User("new-owner", UserType.OWNER);
        assertEquals(owner, session.getCurrentUser());
        assertEquals("Taco Town", database.getTruckByOwner(owner).getName());
        assertEquals(1, database.loadAllTrucks().size());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "FoOd TrUcK 1"})
    void assignsTheLowestAvailableNumberForAnEmptyOrTakenName(String requestedName) {
        final String fileName = "owner-signup.db";
        final DataBase database = createDatabase(fileName);
        final User existingOwner = new User("existing-owner", UserType.OWNER);
        final User otherOwner = new User("other-owner", UserType.OWNER);
        final Location existingLocation = new Location(43.66, -79.39);
        assertTrue(database.newUser(existingOwner, PASSWORD));
        assertTrue(database.newUser(otherOwner, PASSWORD));
        assertTrue(database.saveFoodTruck(
                new FoodTruck("food truck 1", existingLocation, List.of(), List.of()), existingOwner));
        assertTrue(database.saveFoodTruck(
                new FoodTruck("Food Truck 3", existingLocation, List.of(), List.of()), otherOwner));

        final InMemoryCurrentUserDataAccessObject session = new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();
        new SignUpInteractor(new DatabaseSignUpDataAccessObject(database), session, presenter)
                .execute(new SignUpInputData("new-owner", PASSWORD, PASSWORD, UserType.OWNER, requestedName));

        final User newOwner = new User("new-owner", UserType.OWNER);
        assertEquals(newOwner, session.getCurrentUser());
        assertEquals(newOwner, presenter.output.user());
        final DataBase reopened = new DataBase(temporaryDirectory.resolve(fileName).toString());
        assertTrue(reopened.checkPassword("new-owner", PASSWORD));
        final FoodTruck truck = reopened.getTruckByOwner(newOwner);
        assertNotNull(truck, "owner signup must persist a truck");
        assertEquals("Food Truck 2", truck.getName());
        assertEquals(new Location(43.6629, -79.3957), truck.getLocation());
        assertEquals("food truck 1", reopened.getTruckByOwner(existingOwner).getName());
        assertEquals(3, reopened.loadAllTrucks().size());
    }

    @Test
    void rollsBackTheOwnerAccountWhenTheTruckCannotBeSaved() throws SQLException {
        final String fileName = "truck-save-failure.db";
        final DataBase database = createDatabase(fileName);
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + temporaryDirectory.resolve(fileName));
             var statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TRIGGER reject_new_truck BEFORE INSERT ON food_trucks
                    BEGIN SELECT RAISE(ABORT, 'Forced truck save failure'); END
                    """);
        }

        assertRejected(new SignUpInputData("new-owner", PASSWORD, PASSWORD, UserType.OWNER, "Taco Town"),
                new DatabaseSignUpDataAccessObject(database), "Could not save the account. Please try again.");
        assertNull(database.loadUser("new-owner"));
        assertTrue(database.loadAllTrucks().isEmpty());
    }

    @Test
    void mismatchedPasswordsDoNotCreateAnAccount() {
        final DataBase database = createDatabase("mismatch.db");
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new SignUpInteractor(new DatabaseSignUpDataAccessObject(database), session, presenter)
                .execute(new SignUpInputData("sam", PASSWORD, "different-password", UserType.REVIEWER, ""));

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
        assertTrue(accounts.createAccount(new User("sam", UserType.REVIEWER), PASSWORD, ""));
        assertRejected(new SignUpInputData("SAM", PASSWORD, PASSWORD, UserType.OWNER, "Taco Town"),
                accounts, "That username is already taken.");
        assertEquals(UserType.REVIEWER, database.loadUser("sam").getUserType());
        assertTrue(database.loadAllTrucks().isEmpty());
    }

    @Test
    void reportsFailedSaveWithoutStartingASession() {
        assertRejected(new SignUpInputData("sam", PASSWORD, PASSWORD, UserType.REVIEWER, ""),
                (user, password, truckName) -> {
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

    private static boolean unexpectedSave(User user, String password, String truckName) {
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
