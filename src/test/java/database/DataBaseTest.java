    package database;

    import java.io.IOException;
    import java.nio.file.Files;
    import java.nio.file.Path;
    import java.nio.file.Paths;
    import java.nio.file.StandardCopyOption;
    import java.sql.SQLException;

    import entity.User;
    import entity.UserType;
    import org.junit.jupiter.api.AfterEach;
    import org.junit.jupiter.api.BeforeEach;
    import org.junit.jupiter.api.Test;

    import static org.junit.jupiter.api.Assertions.*;

    class DataBaseTest {

        private static final Path SCHEMA_PATH = Paths.get("src/test/java/database/schema.db");
        private static final Path TEST_PATH = Paths.get("src/test/java/database/test.db");

        private DataBase database;

        /**
         * Gives every test a fresh copy of the empty schema.
         */
        @BeforeEach
        void setUp() throws IOException {
            Files.copy(SCHEMA_PATH, TEST_PATH, StandardCopyOption.REPLACE_EXISTING);
            this.database = new DataBase(TEST_PATH.toString());
        }

        /**
         * Removes the copy so no state leaks between tests.
         */
        @AfterEach
        void tearDown() throws IOException {
            Files.deleteIfExists(TEST_PATH);
        }

        @Test
        void testDatabaseFileIsCopied() {
            assertTrue(Files.exists(TEST_PATH));
        }

        @Test
        void getUserThatDoesNotExistReturnsNull() throws SQLException {
            assertNull(database.getUser("nobody"));
        }

        @Test
        void storingDuplicateUsernameFails() throws SQLException {
            boolean inserted1 =  database.storeUser(new User("Alice", UserType.REVIEWER), "password1");
            boolean inserted2 =  database.storeUser(new User("Alice", UserType.REVIEWER), "password1");
            assertTrue(inserted1);
            assertFalse(inserted2);
        }

        @Test
        void dataPersistsAcrossDatabaseInstances() throws SQLException {
            database.storeUser(new User("Alice", UserType.REVIEWER), "password");

            DataBase reopened = new DataBase(TEST_PATH.toString());

            assertNotNull(reopened.getUser("Alice"));
        }

    }