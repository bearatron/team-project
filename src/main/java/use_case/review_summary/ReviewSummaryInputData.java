package use_case.review_summary;

/**
 * The input data for the Review Summary use case.
 */
public class ReviewSummaryInputData {
    private final String truckName;

    /**
     * Creates an input data for review summary.
     *
     * @param truckName the truck whose review's must be summarized.
     */
    public ReviewSummaryInputData(String truckName) {
        this.truckName = truckName;
    }

    public String getTruckName() {
        return truckName;
    }
}
