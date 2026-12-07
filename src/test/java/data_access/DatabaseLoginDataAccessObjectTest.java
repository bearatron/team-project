package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.User;
import entities.UserType;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DatabaseLoginDataAccessObjectTest {
    @TempDir
    private Path temporaryDirectory;

    @Test
    void readsSeededUsersAndChecksTheirDatabasePassword() {
        final DataBase database = new DataBase(
                temporaryDirectory.resolve("users.db").toString());
        database.initialize();
        final User user = new User("sam", UserType.REVIEWER);
        assertTrue(database.newUser(user, "password-123"));
        final DatabaseLoginDataAccessObject loginDataAccess =
                new DatabaseLoginDataAccessObject(database);

        assertEquals(user, loginDataAccess.findUser("sam"));
        assertTrue(loginDataAccess.passwordMatches("SAM", "password-123"));
        assertFalse(loginDataAccess.passwordMatches("sam", "incorrect"));
    }
}
