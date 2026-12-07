package use_case;

/**
 * The average score a truck has in one rating category.
 *
 * @param category the category's name, for example "FOOD_QUALITY"
 * @param average the average score rounded to two decimal places, or {@code null}
 *     if no review rated this category
 * @param count the number of ratings the average is based on
 */
public record CategoryRating(String category, Double average, int count) {
}
