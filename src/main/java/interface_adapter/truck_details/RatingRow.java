package interface_adapter.truck_details;

/**
 * The text shown for one rating category on a truck's page.
 *
 * @param label the category, for example "Food quality"
 * @param valueText the average and count, for example "4.0 (8 ratings)"
 */
public record RatingRow(String label, String valueText) {
}
