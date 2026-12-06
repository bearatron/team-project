package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import java.util.List;

class CuisineInputValidatorTest {

    // ----- parseCuisines -----

    @Test
    void splitsOnCommasAndTrimsEachCuisine() {
        assertEquals(List.of("Korean", "Mexican"),
                CuisineInputValidator.parseCuisines("  Korean ,Mexican  "));
    }

    @Test
    void keepsSingleCuisineWithoutCommas() {
        assertEquals(List.of("Korean-Mexican fusion"),
                CuisineInputValidator.parseCuisines("Korean-Mexican fusion"));
    }

    @Test
    void dropsBlankEntries() {
        assertEquals(List.of("Korean", "Thai"),
                CuisineInputValidator.parseCuisines("Korean, , ,Thai,"));
    }

    @Test
    void removesDuplicatesIgnoringCaseAndKeepsFirstSpelling() {
        assertEquals(List.of("thai", "Korean"),
                CuisineInputValidator.parseCuisines("thai, Korean, Thai, THAI"));
    }

    @Test
    void keepsOrderTyped() {
        assertEquals(List.of("Mexican", "Korean", "Thai"),
                CuisineInputValidator.parseCuisines("Mexican, Korean, Thai"));
    }

    @Test
    void returnsEmptyListForNullOrBlankText() {
        assertEquals(List.of(), CuisineInputValidator.parseCuisines(null));
        assertEquals(List.of(), CuisineInputValidator.parseCuisines(""));
        assertEquals(List.of(), CuisineInputValidator.parseCuisines(" , ,"));
    }

    // ----- findError -----

    @Test
    void findErrorRejectsEmptyList() {
        assertEquals("Enter at least one cuisine.",
                CuisineInputValidator.findError(List.of()));
    }

    @Test
    void findErrorAcceptsAtLeastOneCuisine() {
        assertNull(CuisineInputValidator.findError(List.of("Korean")));
    }
}