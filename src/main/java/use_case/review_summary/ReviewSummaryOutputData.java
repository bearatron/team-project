package use_case.review_summary;

/**
 * The output data for the Review Summary use case.
 */
public class ReviewSummaryOutputData {
    private final String truckName;
    private final String summary;

    /**
     * Creates the output data for a review summary.
     *
     * @param truckName the truck whose reviews were summarized
     * @param summary the summary of the truck's reviews
     */
    public ReviewSummaryOutputData(String truckName, String summary) {
        this.truckName = truckName;
        this.summary = summary;
    }

    public String getTruckName() {
        return truckName;
    }

    public String getSummary() {
        return summary;
    }
}
