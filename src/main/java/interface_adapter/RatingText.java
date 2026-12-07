package interface_adapter;

import java.util.Locale;

/**
 * Turns average ratings into the text shown in the truck list and on a truck's page,
 * so both show ratings the same way.
 */
public final class RatingText {

    /** Shown instead of the overall rating when a truck has no reviews. */
    public static final String NO_REVIEWS_TEXT = "No reviews yet";

    /** Shown instead of a category's average when no review rated it. */
    public static final String NO_RATINGS_TEXT = "No ratings yet";

    private RatingText() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Returns the overall rating with its review count, for example "★ 4.2 (12 reviews)".
     *
     * @param average the average overall rating, or null if there are no reviews
     * @param reviewCount the number of reviews
     * @return the rating text, or NO_REVIEWS_TEXT if there are no reviews
     */
    public static String overall(Double average, int reviewCount) {
        if (average == null || reviewCount == 0) {
            return NO_REVIEWS_TEXT;
        }
        return "★ " + oneDecimal(average) + " (" + plural(reviewCount, "review") + ")";
    }

    /**
     * Returns one category's average with its rating count, for example "4.0 (8 ratings)".
     *
     * @param average the category's average, or null if no review rated it
     * @param ratingCount the number of ratings the average is based on
     * @return the rating text, or NO_RATINGS_TEXT if there are no ratings
     */
    public static String category(Double average, int ratingCount) {
        if (average == null || ratingCount == 0) {
            return NO_RATINGS_TEXT;
        }
        return oneDecimal(average) + " (" + plural(ratingCount, "rating") + ")";
    }

    /**
     * Turns a category's name into a label, for example "FOOD_QUALITY" into "Food quality".
     *
     * @param category the category's name
     * @return the label
     */
    public static String categoryLabel(String category) {
        final String words = category.replace('_', ' ').toLowerCase(Locale.ROOT);
        return words.substring(0, 1).toUpperCase(Locale.ROOT) + words.substring(1);
    }

    /**
     * Writes a number with one decimal place, the same way on every computer.
     *
     * @param value the number
     * @return the number as text, for example "4.2"
     */
    private static String oneDecimal(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    /**
     * Writes a count with a singular or plural noun, for example "1 review" or "3 reviews".
     *
     * @param count the count
     * @param noun the singular noun
     * @return the count and noun
     */
    private static String plural(int count, String noun) {
        if (count == 1) {
            return count + " " + noun;
        }
        return count + " " + noun + "s";
    }
}
