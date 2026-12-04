package entities;

import org.apache.commons.lang3.Validate;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Returns a MenuItem on a menu for a given FoodTruck.
 */
public class MenuItem {
    /** The maximum number of characters in a menu item name. */
    public static final int MAX_NAME_LENGTH = 50;

    /** The maximum number of characters in a menu item description. */
    public static final int MAX_DESCRIPTION_LENGTH = 200;
    private final String name;
    private final String description;
    private final BigDecimal price;

    /**
     * Creates a new FoodTruck with the given name, location, cuisine, and
     * optional photos to be uploaded.
     *
     * @param name The name of the MenuItem.
     * @param description The description of the MenuItem.
     * @param price The price of the MenuItem.
     */
    public MenuItem(String name, String description, BigDecimal price) {
        Validate.notNull(name, "Name cannot be null");
        Validate.isTrue(name.length() <= MAX_NAME_LENGTH,
                "Name must be at most %d characters", MAX_NAME_LENGTH);
        Validate.isTrue(description == null || description.length() <= MAX_DESCRIPTION_LENGTH,
                "Description must be at most %d characters", MAX_DESCRIPTION_LENGTH);

        this.name = name;
        this.description = description;
        this.price = price;
    }

    /**
     * Return the MenuItem from the menu of a FoodTruck.
     *
     * @return the name of the MenuItem.
     */
    public String getName() {
        return name;
    }

    /**
     * Return the price of a certain MenuItem from the menu of a FoodTruck.
     *
     * @return the price of the MenuItem.
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Return the description of a MenuItem from the menu of a FoodTruck.
     *
     * @return the description of the MenuItem.
     */
    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format("%s $%.2f", name, price);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MenuItem menuItem = (MenuItem) o;
        return Objects.equals(name, menuItem.name)
                && Objects.equals(description, menuItem.description)
                && Objects.equals(price, menuItem.price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, price);
    }
}
