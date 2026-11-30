package use_case.sort_reviews;

/**
 * How the sort-reviews use case reports its result.
 * The use case owns this interface, and the presenter in the interface
 * adapter layer implements it, so the use case never depends on how results
 * are displayed.
 */
public interface SortReviewsOutputBoundary {
    /**
     * Presents the sorted reviews.
     *
     * @param output the sorted reviews and the category they were sorted by.
     * The list is empty if the truck has no reviews
     */
    void prepareSuccessView(SortReviewsOutputData output);
    /**
     * Presents an error.
     *
     * @param errorMessage a message that can be shown to the user
     */
    void prepareFailView(String errorMessage);
}
