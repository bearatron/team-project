package use_case.view_reviews;

/**
 * Input data for the View Reviews use case: the name of the truck whose reviews to show.
 */
public class ViewReviewsInputData {
    private final String truckName;

    /**
     * Creates the input data.
     *
     * @param truckName the name of the truck whose reviews should be shown
     */
    public ViewReviewsInputData(String truckName) {
        this.truckName = truckName;
    }

    /**
     * Returns the truck name.
     *
     * @return the truck name
     */
    public String getTruckName() {
        return truckName;
    }
}
