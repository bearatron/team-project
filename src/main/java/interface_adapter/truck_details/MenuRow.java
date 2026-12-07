package interface_adapter.truck_details;

/**
 * The text shown for one menu item on a truck's page.
 *
 * @param name the item's name
 * @param priceText the item's price, for example "$8.50"
 * @param description the item's description; empty if it has none
 */
public record MenuRow(String name, String priceText, String description) {
}
