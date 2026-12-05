package interface_adapter.cuisine_form;

/**
 * The state for the Cuisine Form View Model: the cuisine text field, the
 * price range shown beside it, and any message to show.
 */
public class CuisineFormState {
    private String cuisineText = "";
    private String priceRangeText = "";
    private String errorMessage;
    private String successMessage;

    /**
     * Returns the cuisines shown in the form, separated by commas.
     *
     * @return the cuisine field's text
     */
    public String getCuisineText() {
        return cuisineText;
    }

    /**
     * Sets the cuisines shown in the form.
     *
     * @param cuisineText the cuisine field's text, for example "Korean, Mexican"
     */
    public void setCuisineText(String cuisineText) {
        this.cuisineText = cuisineText;
    }

    /**
     * Returns the price range text shown in the form.
     *
     * @return the price range, for example "$8.50 - $12.00"
     */
    public String getPriceRangeText() {
        return priceRangeText;
    }

    /**
     * Sets the price range text shown in the form.
     *
     * @param priceRangeText the price range, ready to display
     */
    public void setPriceRangeText(String priceRangeText) {
        this.priceRangeText = priceRangeText;
    }

    /**
     * Returns the error message to show, or null if there is no error.
     *
     * @return the error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message to show.
     *
     * @param errorMessage the error message, or null to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Returns the success message to show, or null if there is none.
     *
     * @return the success message
     */
    public String getSuccessMessage() {
        return successMessage;
    }

    /**
     * Sets the success message to show.
     *
     * @param successMessage the success message, or null to clear it
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }
}
