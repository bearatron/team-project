package use_case;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Cleans and checks the cuisine text an owner types in, so that editing a
 * truck's cuisines and signing up with a new truck apply the same rules and
 * error messages.
 */
public final class CuisineInputValidator {

    /** The character that separates cuisines in the text field. */
    private static final String SEPARATOR = ",";

    private CuisineInputValidator() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Splits comma-separated cuisine text into a clean list of cuisines.
     * Each entry is trimmed, blank entries are dropped, and duplicates that
     * differ only in capitalization are removed, keeping the first spelling.
     * For example, "Korean, , mexican, Mexican" becomes [Korean, mexican].
     *
     * @param cuisineText the cuisines as typed by the user, possibly null
     * @return the cleaned cuisines in the order typed; empty if there are none
     */
    public static List<String> parseCuisines(String cuisineText) {
        final List<String> cuisines = new ArrayList<>();
        if (cuisineText == null) {
            return cuisines;
        }
        final Set<String> seen = new HashSet<>();
        for (String part : cuisineText.split(SEPARATOR)) {
            final String cuisine = part.trim();
            if (!cuisine.isEmpty() && seen.add(cuisine.toLowerCase(Locale.ROOT))) {
                cuisines.add(cuisine);
            }
        }
        return cuisines;
    }

    /**
     * Checks an already-parsed cuisine list against the cuisine rules.
     *
     * @param cuisines the cleaned cuisines from parseCuisines
     * @return a message describing the problem, or null if the cuisines are valid
     */
    public static String findError(List<String> cuisines) {
        String error = null;
        if (cuisines.isEmpty()) {
            error = "Enter at least one cuisine.";
        }
        return error;
    }
}
