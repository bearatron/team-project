package interface_adapter.truck_list;

/**
 * The text shown on one card in the truck list.
 *
 * @param name the truck's name, also used to select it
 * @param ratingText the overall rating, for example "★ 4.2 (12 reviews)"
 * @param priceText the price range, or an empty string if the menu is empty
 * @param cuisineText the cuisines, shortened to fit on one line
 * @param cuisineTooltip every cuisine, shown when hovering over the shortened text
 */
public record TruckCardRow(String name, String ratingText, String priceText,
                           String cuisineText, String cuisineTooltip) {
}
