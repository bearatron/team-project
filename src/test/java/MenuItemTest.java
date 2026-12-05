import entities.MenuItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;


class MenuItemTest {
    @Test
    void toStringShowsTwoDecimalPlaces() {
        MenuItem item = new MenuItem("Taco", "Taco al Pastor", new BigDecimal("4.5"));

        assertEquals("Taco $4.50", item.toString());
    }

    @Test
    void rejectsPriceWithTooManyDecimals() {
        assertThrows(IllegalArgumentException.class, () ->
                new MenuItem("Taco", "", new BigDecimal("4.999")));
    }

    @Test
    void acceptsPriceWithTwoDecimals() {
        assertDoesNotThrow(() -> new MenuItem("Taco", "", new BigDecimal("4.99")));
    }

    @Test
    void rejectsNullPrice() {
        assertThrows(NullPointerException.class, () ->
                new MenuItem("Taco", "", null));
    }
}