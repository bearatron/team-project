package use_case.review_summary;

import java.util.Set;

/**
 * Interface to for interacting with summary API.
 */
public interface SummarizeReviews {
    /**
     * Produces a summary of the given textual reviews.
     *
     * @param reviews the textual reviews to summarize
     * @return the summary of the reviews
     */
    String summarizeReviews(Set<String> reviews);
}
