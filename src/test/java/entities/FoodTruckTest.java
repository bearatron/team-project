package entities;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class FoodTruckTest {

    @Test
    void updateLocationChangesCoordinates() {
        FoodTruck truck = new FoodTruck(
                "Test Truck",
                new Location(0.0, 0.0),
                List.of("Mexican"),
                List.of()
        );

        truck.updateLocation(new Location(43.66, -79.39));

        assertEquals(43.66, truck.getLocation().getLatitude(), 1e-9);
        assertEquals(-79.39, truck.getLocation().getLongitude(), 1e-9);
    }

    @Test
    void addMenuItemAddsToMenu() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Mexican"), List.of());
        MenuItem taco = new MenuItem("Taco", "Beef taco", new BigDecimal("4.50"));

        truck.addMenuItem(taco);

        assertEquals(1, truck.getMenu().size());
        assertEquals("Taco", truck.getMenu().getFirst().getName());
    }

    @Test
    void addMenuItemRejectsDuplicateName() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Mexican"), List.of());
        truck.addMenuItem(new MenuItem("Taco", "Beef taco", new BigDecimal("4.50")));

        assertThrows(IllegalArgumentException.class, () ->
                truck.addMenuItem(new MenuItem("taco", "Chicken taco", new BigDecimal("5.00"))));
    }

    @Test
    void hasMenuItemIgnoresCase() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Mexican"), List.of());
        truck.addMenuItem(new MenuItem("Taco", "Beef taco", new BigDecimal("4.50")));

        assertTrue(truck.hasMenuItem("taco"));
        assertFalse(truck.hasMenuItem("Burrito"));
    }

    private static MenuItem item(String name) {
        return new MenuItem(name, "Test description", new BigDecimal("5.00"));
    }

    @Test
    void removeMenuItemRemovesExistingItem() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Mexican"), List.of());

        truck.addMenuItem(item("Poutine"));

        truck.removeMenuItem("Poutine");

        assertFalse(truck.hasMenuItem("Poutine"));
        assertTrue(truck.getMenu().isEmpty());
    }

    @Test
    void removeMenuItemIgnoresCase() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Mexican"), List.of());
        truck.addMenuItem(new MenuItem("Taco", "Beef taco", new BigDecimal("4.50")));

        truck.addMenuItem(item("Poutine"));

        truck.removeMenuItem("pOuTiNe");

        assertFalse(truck.hasMenuItem("Poutine"));
    }

    @Test
    void removeMenuItemOnlyRemovesMatchingItem() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Mexican"), List.of());

        truck.addMenuItem(item("Poutine"));
        truck.addMenuItem(item("Fries"));

        truck.removeMenuItem("Poutine");

        assertEquals(1, truck.getMenu().size());
        assertTrue(truck.hasMenuItem("Fries"));
    }

    @Test
    void removeMenuItemThrowsWhenItemNotOnMenu() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Mexican"), List.of());
        truck.addMenuItem(new MenuItem("Taco", "Beef taco", new BigDecimal("4.50")));

        truck.addMenuItem(item("Poutine"));

        assertThrows(IllegalArgumentException.class,
                () -> truck.removeMenuItem("Tacos"));
        assertTrue(truck.hasMenuItem("Poutine"));
    }

    @Test
    void removeMenuItemThrowsWhenNameIsNull() {
        FoodTruck truck = new FoodTruck(
                "", new Location(0.0, 0.0), List.of("Mexican"), List.of());
        truck.addMenuItem(new MenuItem("Taco", "Beef taco", new BigDecimal("4.50")));

        assertThrows(IllegalArgumentException.class,
                () -> truck.removeMenuItem(null));
    }

    @Test
    void updateMenuItemReplacesItemAndKeepsPosition() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Korean"), List.of());
        truck.addMenuItem(item("Bibimbap"));
        truck.addMenuItem(item("Tteokbokki"));
        truck.addMenuItem(item("Kimbap"));

        truck.updateMenuItem("Tteokbokki",
                new MenuItem("Spicy Tteokbokki", "Extra spicy", new BigDecimal("9.50")));

        MenuItem updated = truck.getMenu().get(1);
        assertEquals(3, truck.getMenu().size());
        assertEquals("Spicy Tteokbokki", updated.getName());
        assertEquals("Extra spicy", updated.getDescription());
        assertEquals(new BigDecimal("9.50"), updated.getPrice());
        assertFalse(truck.hasMenuItem("Tteokbokki"));
    }

    @Test
    void updateMenuItemFindsItemIgnoringCase() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Korean"), List.of());
        truck.addMenuItem(item("Bibimbap"));

        truck.updateMenuItem("bIbImBaP", item("Dolsot Bibimbap"));

        assertTrue(truck.hasMenuItem("Dolsot Bibimbap"));
    }

    @Test
    void updateMenuItemAllowsChangingOnlyCapitalization() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Korean"), List.of());
        truck.addMenuItem(item("bibimbap"));

        truck.updateMenuItem("bibimbap", item("Bibimbap"));

        assertEquals("Bibimbap", truck.getMenu().getFirst().getName());
    }

    @Test
    void updateMenuItemRejectsNameOfAnotherItem() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Korean"), List.of());
        truck.addMenuItem(item("Bibimbap"));
        truck.addMenuItem(item("Kimbap"));

        assertThrows(IllegalArgumentException.class,
                () -> truck.updateMenuItem("Kimbap", item("bibimbap")));
        assertEquals("Kimbap", truck.getMenu().get(1).getName());
    }

    @Test
    void updateMenuItemThrowsWhenItemNotOnMenu() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Korean"), List.of());
        truck.addMenuItem(item("Bibimbap"));

        assertThrows(IllegalArgumentException.class,
                () -> truck.updateMenuItem("Ramen", item("Ramen")));
        assertEquals(1, truck.getMenu().size());
    }

    @Test
    void updateMenuItemThrowsWhenArgumentIsNull() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Korean"), List.of());
        truck.addMenuItem(item("Bibimbap"));

        assertThrows(IllegalArgumentException.class,
                () -> truck.updateMenuItem(null, item("Ramen")));
        assertThrows(IllegalArgumentException.class,
                () -> truck.updateMenuItem("Bibimbap", null));
    }

    @Test
    void getMenuItemFindsItemIgnoringCase() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Korean"), List.of());
        MenuItem bibimbap = item("Bibimbap");
        truck.addMenuItem(bibimbap);

        assertSame(bibimbap, truck.getMenuItem("bibimbap"));
    }

    @Test
    void getMenuItemReturnsNullWhenItemNotOnMenu() {
        FoodTruck truck = new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Korean"), List.of());
        truck.addMenuItem(item("Bibimbap"));

        assertNull(truck.getMenuItem("Ramen"));
    }

    // ----- Price range (calculated from the menu) and cuisines (issue #51) -----

    private static FoodTruck koreanTruck() {
        return new FoodTruck(
                "Test Truck", new Location(0.0, 0.0), List.of("Korean"), List.of());
    }

    private static PriceRange range(String min, String max) {
        return new PriceRange(new BigDecimal(min), new BigDecimal(max));
    }

    private static MenuItem pricedItem(String name, String price) {
        return new MenuItem(name, "Test description", new BigDecimal(price));
    }

    @Test
    void getPriceRangeIsNullWhenMenuIsEmpty() {
        assertNull(koreanTruck().getPriceRange());
    }

    @Test
    void getPriceRangeUsesCheapestAndMostExpensiveItems() {
        FoodTruck truck = koreanTruck();
        truck.addMenuItem(pricedItem("Tteokbokki", "8.50"));
        truck.addMenuItem(pricedItem("Bibimbap", "12.00"));
        truck.addMenuItem(pricedItem("Kimbap", "6.25"));

        assertEquals(range("6.25", "12.00"), truck.getPriceRange());
    }

    @Test
    void getPriceRangeWithOneItemHasSameMinAndMax() {
        FoodTruck truck = koreanTruck();
        truck.addMenuItem(pricedItem("Bibimbap", "12.00"));

        assertEquals(range("12.00", "12.00"), truck.getPriceRange());
    }

    @Test
    void getPriceRangeFollowsMenuChanges() {
        FoodTruck truck = koreanTruck();
        truck.addMenuItem(pricedItem("Bibimbap", "12.00"));
        truck.addMenuItem(pricedItem("Kimbap", "6.25"));

        truck.removeMenuItem("Kimbap");
        truck.updateMenuItem("Bibimbap", pricedItem("Bibimbap", "13.50"));

        assertEquals(range("13.50", "13.50"), truck.getPriceRange());
    }

    @Test
    void updateCuisineTypeReplacesCuisines() {
        FoodTruck truck = koreanTruck();

        truck.updateCuisineType(List.of("Korean", "Mexican"));

        assertEquals(List.of("Korean", "Mexican"), truck.getCuisineType());
    }

    @Test
    void updateCuisineTypeRejectsEmptyListAndKeepsOldCuisines() {
        FoodTruck truck = koreanTruck();

        assertThrows(IllegalArgumentException.class, () -> truck.updateCuisineType(List.of()));
        assertEquals(List.of("Korean"), truck.getCuisineType());
    }

    @Test
    void updateCuisineTypeRejectsNullList() {
        FoodTruck truck = koreanTruck();

        assertThrows(IllegalArgumentException.class, () -> truck.updateCuisineType(null));
    }

    @Test
    void updateCuisineTypeRejectsBlankCuisineAndKeepsOldCuisines() {
        FoodTruck truck = koreanTruck();

        assertThrows(IllegalArgumentException.class,
                () -> truck.updateCuisineType(List.of("Mexican", "  ")));
        assertEquals(List.of("Korean"), truck.getCuisineType());
    }

    @Test
    void updateCuisineTypeCopiesTheGivenList() {
        FoodTruck truck = koreanTruck();
        List<String> cuisines = new ArrayList<>(List.of("Mexican"));

        truck.updateCuisineType(cuisines);
        cuisines.add("Thai");

        assertEquals(List.of("Mexican"), truck.getCuisineType());
    }

    @Test
    void getCuisineTypeCannotBeChangedFromOutside() {
        FoodTruck truck = koreanTruck();

        assertThrows(UnsupportedOperationException.class,
                () -> truck.getCuisineType().add("Thai"));
    }
}