package use_case.review_summary;

import java.util.List;

/**
 * DAO interface for the review summarizer used by the Review Summary Use Case.
 */
public interface ReviewSummarizerDataAccessInterface {

    /**
     * Produces a short summary of the given review texts.
     *
     * @param reviews the review texts to summarize; not empty
     * @return the summary, or {@code null} if one couldn't be produced
     */
    String summarizeReviews(List<String> reviews);
}
