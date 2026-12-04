package entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

class PriceRangeTest {

    // ----- Valid ranges -----

    @Test
    void storesMinAndMax() {
        PriceRange range = new PriceRange(new BigDecimal("5.00"), new BigDecimal("15.00"));

        assertEquals(new BigDecimal("5.00"), range.getMin());
        assertEquals(new BigDecimal("15.00"), range.getMax());
    }

    @Test
    void allowsZeroMin() {
        PriceRange range = new PriceRange(BigDecimal.ZERO, new BigDecimal("10.00"));

        assertEquals(0, BigDecimal.ZERO.compareTo(range.getMin()));
    }

    @Test
    void allowsMinEqualToMax() {
        PriceRange range = new PriceRange(new BigDecimal("8.00"), new BigDecimal("8.00"));

        assertEquals(0, range.getMin().compareTo(range.getMax()));
    }

    @Test
    void allowsTwoDecimalPlaces() {
        PriceRange range = new PriceRange(new BigDecimal("4.99"), new BigDecimal("12.75"));

        assertEquals(new BigDecimal("4.99"), range.getMin());
    }

    // ----- Invalid ranges (the entity's safety net) -----

    @Test
    void rejectsNullMin() {
        assertThrows(NullPointerException.class, () ->
                new PriceRange(null, new BigDecimal("10.00")));
    }

    @Test
    void rejectsNullMax() {
        assertThrows(NullPointerException.class, () ->
                new PriceRange(new BigDecimal("5.00"), null));
    }

    @Test
    void rejectsNegativeMin() {
        assertThrows(IllegalArgumentException.class, () ->
                new PriceRange(new BigDecimal("-1.00"), new BigDecimal("10.00")));
    }

    @Test
    void rejectsNegativeMax() {
        assertThrows(IllegalArgumentException.class, () ->
                new PriceRange(BigDecimal.ZERO, new BigDecimal("-1.00")));
    }

    @Test
    void rejectsMinGreaterThanMax() {
        assertThrows(IllegalArgumentException.class, () ->
                new PriceRange(new BigDecimal("20.00"), new BigDecimal("10.00")));
    }

    @Test
    void rejectsTooManyDecimalsInMin() {
        assertThrows(IllegalArgumentException.class, () ->
                new PriceRange(new BigDecimal("5.001"), new BigDecimal("10.00")));
    }

    @Test
    void rejectsTooManyDecimalsInMax() {
        assertThrows(IllegalArgumentException.class, () ->
                new PriceRange(new BigDecimal("5.00"), new BigDecimal("10.999")));
    }

    // ----- hasValidDecimals -----

    @Test
    void hasValidDecimalsAcceptsUpToTwoPlaces() {
        assertTrue(PriceRange.hasValidDecimals(new BigDecimal("12")));
        assertTrue(PriceRange.hasValidDecimals(new BigDecimal("12.5")));
        assertTrue(PriceRange.hasValidDecimals(new BigDecimal("12.50")));
    }

    @Test
    void hasValidDecimalsIgnoresTrailingZeros() {
        assertTrue(PriceRange.hasValidDecimals(new BigDecimal("12.500")));
    }

    @Test
    void hasValidDecimalsRejectsMoreThanTwoPlaces() {
        assertFalse(PriceRange.hasValidDecimals(new BigDecimal("12.505")));
    }

    // ----- toString -----

    @Test
    void toStringShowsBothPricesWithTwoDecimals() {
        PriceRange range = new PriceRange(new BigDecimal("8.5"), new BigDecimal("12"));

        assertEquals("$8.50 - $12.00", range.toString());
    }

    // ----- equals and hashCode -----

    @Test
    void equalRangesWithDifferentScalesAreEqual() {
        PriceRange a = new PriceRange(new BigDecimal("8.5"), new BigDecimal("10"));
        PriceRange b = new PriceRange(new BigDecimal("8.50"), new BigDecimal("10.00"));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void differentRangesAreNotEqual() {
        PriceRange a = new PriceRange(new BigDecimal("5.00"), new BigDecimal("10.00"));
        PriceRange b = new PriceRange(new BigDecimal("5.00"), new BigDecimal("12.00"));

        assertNotEquals(a, b);
    }

    @Test
    void isNotEqualToNullOrOtherType() {
        PriceRange range = new PriceRange(new BigDecimal("5.00"), new BigDecimal("10.00"));

        assertNotEquals(null, range);
        assertNotEquals("$5.00 - $10.00", range);
    }
}