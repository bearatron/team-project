import data_access.DataBase;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

public class DataBaseTest {
    @Test
    void fetchUser1() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        User fromDatabase = database.getUser("Bob");
        assert(fromDatabase.equals(new User("Bob", UserType.REVIEWER)));
    }

    @Test
    void fetchUser2() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        User fromDatabase = database.getUser("Craig");
        assert(fromDatabase.equals(new User("Craig", UserType.OWNER)));
    }

    @Test
    void fetchNonExistent() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        User fromDatabase = database.getUser("not-real!");
        assert(fromDatabase == null);
    }
}

