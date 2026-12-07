package interface_adapter.truck_details;

import java.util.List;

/**
 * The state for the Truck Details View Model.
 */
public class TruckDetailsState {
    private String name = "";
    private String ratingText = "";
    private String cuisineText = "";
    private String priceText = "";
    private List<RatingRow> ratingRows = List.of();
    private List<MenuRow> menuRows = List.of();
    private String errorMessage;

    /**
     * Returns the truck's name.
     *
     * @return the name; empty if no truck is loaded
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the truck's name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the overall rating text, for example "★ 4.2 (12 reviews)".
     *
     * @return the rating text
     */
    public String getRatingText() {
        return ratingText;
    }

    /**
     * Sets the overall rating text.
     *
     * @param ratingText the rating text
     */
    public void setRatingText(String ratingText) {
        this.ratingText = ratingText;
    }

    /**
     * Returns every cuisine as one line of text.
     *
     * @return the cuisines, for example "Korean, Japanese"
     */
    public String getCuisineText() {
        return cuisineText;
    }

    /**
     * Sets the cuisine text.
     *
     * @param cuisineText the cuisines as one line of text
     */
    public void setCuisineText(String cuisineText) {
        this.cuisineText = cuisineText;
    }

    /**
     * Returns the price range text.
     *
     * @return the price range, or an empty string if the menu is empty
     */
    public String getPriceText() {
        return priceText;
    }

    /**
     * Sets the price range text.
     *
     * @param priceText the price range, or an empty string if the menu is empty
     */
    public void setPriceText(String priceText) {
        this.priceText = priceText;
    }

    /**
     * Returns one row per rating category, for the Overview tab.
     *
     * @return the rating rows
     */
    public List<RatingRow> getRatingRows() {
        return ratingRows;
    }

    /**
     * Sets the rating rows.
     *
     * @param ratingRows one row per rating category
     */
    public void setRatingRows(List<RatingRow> ratingRows) {
        this.ratingRows = List.copyOf(ratingRows);
    }

    /**
     * Returns one row per menu item, for the Menu tab.
     *
     * @return the menu rows; empty if the menu is empty
     */
    public List<MenuRow> getMenuRows() {
        return menuRows;
    }

    /**
     * Sets the menu rows.
     *
     * @param menuRows one row per menu item
     */
    public void setMenuRows(List<MenuRow> menuRows) {
        this.menuRows = List.copyOf(menuRows);
    }

    /**
     * Returns the error message, if the truck could not be loaded.
     *
     * @return the error message, or null if there is none
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message.
     *
     * @param errorMessage the error message, or null to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
