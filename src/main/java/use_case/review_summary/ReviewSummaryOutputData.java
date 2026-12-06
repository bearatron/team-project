package use_case.review_summary;

/**
 * The output data for the Review Summary use case.
 */
public class ReviewSummaryOutputData {
    private final String summary;

    /**
     * Creates the output data for a modified review summary.
     *
     * @param summary the new summary
     */
    public ReviewSummaryOutputData(String summary) {
        this.summary = summary;
    }

    public String getSummary() {
        return summary;
    }
}
