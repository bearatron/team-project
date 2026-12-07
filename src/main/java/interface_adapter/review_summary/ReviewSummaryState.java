package interface_adapter.review_summary;

/**
 * The state for the Review Summary view. Exactly one of the summary and the error is set
 * after the use case runs.
 */
public class ReviewSummaryState {
    private String truckName;
    private String summary;
    private String error;

    public String getTruckName() {
        return truckName;
    }

    public String getSummary() {
        return summary;
    }

    public String getError() {
        return error;
    }

    public void setTruckName(String truckName) {
        this.truckName = truckName;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public void setError(String error) {
        this.error = error;
    }
}
