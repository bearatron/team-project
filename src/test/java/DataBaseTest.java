import data_access.DataBase;
import entities.Location;
import entities.MenuItem;
import entities.FoodTruck;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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
    void fetchNonExistentUser() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        User fromDatabase = database.getUser("not-real!");
        assert(fromDatabase == null);
    }

    @Test
    void fetchLocation1() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        Location location = database.getTruckLocation("Smoke & Spice");
        assertEquals(44.0501, location.getLatitude(), 1e-9);
        assertEquals(-79.4702, location.getLongitude(), 1e-9);
    }

    @Test
    void fetchLocation2() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        Location location = database.getTruckLocation("Noodle Wagon");
        assertEquals(44.0654, location.getLatitude(), 1e-9);
        assertEquals(-79.452, location.getLongitude(), 1e-9);
    }

    @Test
    void fetchMenu1() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        List<MenuItem> menu = database.getMenu("Smoke & Spice");
        assertEquals(List.of(
                new MenuItem("Brisket Sandwich", "Slow-smoked brisket on a brioche bun", new BigDecimal("13.00")),
                new MenuItem("Mac & Cheese", "Three-cheese baked macaroni", new BigDecimal("7.00"))
        ), menu);
    }

    @Test
    void fetchMenu2() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        List<MenuItem> menu = database.getMenu("Noodle Wagon");
        assertEquals(List.of(
                new MenuItem("Pad Thai", "Rice noodles, tamarind sauce, peanuts", new BigDecimal("12.00")),
                new MenuItem("Veggie Ramen", "Miso broth with tofu and greens", new BigDecimal("11.00"))
        ), menu);
    }

    @Test
    void fetchTruck() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        FoodTruck foodTruck = database.getTruck("Smoke & Spice");

        assertEquals(List.of(
                new MenuItem("Brisket Sandwich", "Slow-smoked brisket on a brioche bun", new BigDecimal("13.00")),
                new MenuItem("Mac & Cheese", "Three-cheese baked macaroni", new BigDecimal("7.00"))
        ), foodTruck.getMenu());

        assertEquals(44.0501, foodTruck.getLocation().getLatitude(), 1e-9);
        assertEquals(-79.4702, foodTruck.getLocation().getLongitude(), 1e-9);
    }

    @Test
    void fetchNonExistentTruck() throws SQLException {
        DataBase database = new DataBase("src/test/java/test_database.db");
        FoodTruck foodTruck = database.getTruck("not-real!");
//        System.out.println(foodTruck);
        assertNull(foodTruck);
    }
}

