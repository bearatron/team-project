package interface_adapter.review_summary;

/**
 * The state for the Review Summary view.
 */
public class ReviewSummaryState {
    private String summary;
    private String error;

    public String getSummary() {
        return summary;
    }

    public String getError() {
        return error;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public void setError(String error) {
        this.error = error;
    }

}
