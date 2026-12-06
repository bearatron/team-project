package entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MenuItemTest {

    @Test
    void rejectsNameTooLong() {
        String longName = "a".repeat(MenuItem.MAX_NAME_LENGTH + 1);
        assertThrows(IllegalArgumentException.class, () ->
                new MenuItem(longName, "", new BigDecimal("1.00")));
    }

    @Test
    void rejectsDescriptionTooLong() {
        String longDescription = "a".repeat(MenuItem.MAX_DESCRIPTION_LENGTH + 1);
        assertThrows(IllegalArgumentException.class, () ->
                new MenuItem("Taco", longDescription, new BigDecimal("1.00")));
    }

        @Test
        void toStringShowsTwoDecimalPlaces() {
            MenuItem item = new MenuItem("Taco", "Taco al Pastor", new BigDecimal("4.5"));

            assertEquals("Taco $4.50", item.toString());
        }
    }
