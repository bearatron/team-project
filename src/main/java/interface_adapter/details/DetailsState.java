package interface_adapter.details;

/**
 * The state for the Details View Model.
 */
public class DetailsState {
    private String currentViewName;

    public String getCurrentViewName() {
        return currentViewName;
    }

    public void setCurrentViewName(String newViewName) {
        this.currentViewName = newViewName;
    }

}
