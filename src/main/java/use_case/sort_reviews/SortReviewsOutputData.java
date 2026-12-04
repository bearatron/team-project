package use_case.sort_reviews;

import entities.Category;

import java.util.List;
import java.util.Objects;

/**
 * The result of sorting a truck's reviews.
 *
 * @param category the rating category the reviews are sorted by
 * @param reviews the sorted reviews; the list is empty if the truck has none
 */
public record SortReviewsOutputData(
        Category category, List<SortedReviewData> reviews) {

    /**
     * Creates the result. It keeps its own unmodifiable copy of the reviews,
     * so later changes to the caller's list do not change the result.
     *
     * @throws NullPointerException if {@code category} or {@code reviews} is
     *     {@code null}, or if {@code reviews} contains a {@code null} element
     */
    public SortReviewsOutputData {
        Objects.requireNonNull(category, "category must be non-null");
        reviews = List.copyOf(reviews);
    }
}