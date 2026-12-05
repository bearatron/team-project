package use_case.view_owner_menu;

import java.math.BigDecimal;

/**
 * A lightweight object to store info about a menu item for display on the
 * owner's menu.
 *
 * @param name the item's name
 * @param description the item's description, which may be empty
 * @param price the item's price
 */
public record MenuItemInfo(String name, String description, BigDecimal price) {
}
