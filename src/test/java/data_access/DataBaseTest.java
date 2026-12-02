package data_access;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DataBaseTest {

    private static final Path SCHEMA_PATH = Paths.get("src/test/java/data_access/schema.db");
    private static final Path TEST_PATH = Paths.get("src/test/java/data_access/test.db");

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
}