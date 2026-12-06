package use_case.view_truck_details;

import java.math.BigDecimal;

/**
 * One item on a truck's menu, as shown to users.
 *
 * @param name the item's name
 * @param description the item's description; may be empty
 * @param price the item's price
 */
public record TruckMenuItem(String name, String description, BigDecimal price) {
}
