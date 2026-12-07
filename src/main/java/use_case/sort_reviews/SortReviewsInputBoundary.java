package use_case.sort_reviews;

/**
 * The entry point to the sort-reviews use case.
 * The controller calls this interface, and the interactor implements it.
 * The controller thus never depends on the interactor's code.
 */

public interface SortReviewsInputBoundary {
    /**
     * Sorts through a truck's reviews, and reports the result as the sorted message,
     * or as an error message if the message does not exist.
     *
     * @param input the truck, rating category, and direction
     */
    void execute(SortReviewsInputData input);
}
