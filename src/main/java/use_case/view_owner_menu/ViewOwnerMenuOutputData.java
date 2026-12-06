package use_case.view_owner_menu;

import java.util.List;

/**
 * Output Data for the View Owner Menu Use Case.
 */
public class ViewOwnerMenuOutputData {
    private final List<MenuItemInfo> items;

    /**
     * Creates output data holding the items on the owner's menu, in menu order.
     * Makes a copy so that later changes to the given list do not affect it.
     *
     * @param items the menu items; empty if the menu has no items
     */
    public ViewOwnerMenuOutputData(List<MenuItemInfo> items) {
        this.items = List.copyOf(items);
    }

    /**
     * Returns the items on the owner's menu, in menu order.
     *
     * @return an unmodifiable list of menu items
     */
    public List<MenuItemInfo> getItems() {
        return items;
    }
}
