import data_access.DataBase;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

public class DataBaseTest {
    @Test
    void fetchUser1() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        User fromDatabase = database.getUser("Joshua Morton");
        assert(fromDatabase.equals(new User("Joshua Morton", UserType.REVIEWER)));
    }

    @Test
    void fetchUser2() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        User fromDatabase = database.getUser("kmcgiven0");
        assert(fromDatabase.equals(new User("kmcgiven0", UserType.OWNER)));
    }

    @Test
    void fetchNonExistent() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        User fromDatabase = database.getUser("not-real!");
        assert(fromDatabase == null);
    }
}

