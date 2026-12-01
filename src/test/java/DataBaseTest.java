import data_access.DataBase;
import entities.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DataBaseTest {
    @Test
    void fetchUser1() throws SQLException {
        DataBase database = new DataBase("src/test/java/mock_database.db");
        User fromDatabase = database.getUser("Bob");
        assert(fromDatabase.equals(new User("Bob", UserType.REVIEWER)));
    }

    @Test
    void fetchUser2() throws SQLException {
        DataBase database = new DataBase("src/test/java/mock_database.db");
        User fromDatabase = database.getUser("Craig");
        assert(fromDatabase.equals(new User("Craig", UserType.OWNER)));
    }

    @Test
    void fetchNonExistentUser() throws SQLException {
        DataBase database = new DataBase("src/test/java/mock_database.db");
        User fromDatabase = database.getUser("not-real!");
        assert(fromDatabase == null);
    }

    @Test
    void fetchLocation1() throws SQLException {
        DataBase database = new DataBase("src/test/java/mock_database.db");
        Location location = database.getTruckLocation("Smoke & Spice");
        assertEquals(44.0501, location.getLatitude(), 1e-9);
        assertEquals(-79.4702, location.getLongitude(), 1e-9);
    }

    @Test
    void fetchLocation2() throws SQLException {
        DataBase database = new DataBase("src/test/java/mock_database.db");
        Location location = database.getTruckLocation("Noodle Wagon");
        assertEquals(44.0654, location.getLatitude(), 1e-9);
        assertEquals(-79.452, location.getLongitude(), 1e-9);
    }

    @Test
    void fetchMenu1() throws SQLException {
        DataBase database = new DataBase("src/test/java/mock_database.db");
        List<MenuItem> menu = database.getMenu("Smoke & Spice");
        assertEquals(List.of(
                new MenuItem("Brisket Sandwich", "Slow-smoked brisket on a brioche bun", new BigDecimal("13.00")),
                new MenuItem("Mac & Cheese", "Three-cheese baked macaroni", new BigDecimal("7.00"))
        ), menu);
    }

    @Test
    void fetchMenu2() throws SQLException {
        DataBase database = new DataBase("src/test/java/mock_database.db");
        List<MenuItem> menu = database.getMenu("Noodle Wagon");
        assertEquals(List.of(
                new MenuItem("Pad Thai", "Rice noodles, tamarind sauce, peanuts", new BigDecimal("12.00")),
                new MenuItem("Veggie Ramen", "Miso broth with tofu and greens", new BigDecimal("11.00"))
        ), menu);
    }

    @Test
    void fetchTruck() throws SQLException {
        DataBase database = new DataBase("src/test/java/mock_database.db");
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
        DataBase database = new DataBase("src/test/java/mock_database.db");
        FoodTruck foodTruck = database.getTruck("not-real!");
        assertNull(foodTruck);
    }

    @Test
    void saveTruck() throws SQLException {
        FoodTruck truck = new FoodTruck(
                "Craig's Fried Chicken", new Location(1.0, 2.0), List.of("Fried Chicken"), List.of()
                );

        truck.addItem(new MenuItem("Ultra deep fried chicken", "The most deep chicken in the county", new BigDecimal("12.50")));
        truck.addItem(new MenuItem("Ultra deep fried chicken sandwich", "The most deep chicken sandwich in the county", new BigDecimal("15.00")));

        User user = new User("James", UserType.REVIEWER);
        Review review = Review.fromInApp(user, Map.of(Category.OVERALL, 3, Category.FOOD_QUALITY, 2, Category.SERVICE, 5, Category.VALUE_FOR_MONEY, 1), "Food was mid ngl", List.of(), LocalDateTime.now());
        truck.addReview(review);

        DataBase database = new DataBase("src/test/java/init_database.db");
        database.saveTruck(truck, new User("Craig", UserType.OWNER));
    }
}

