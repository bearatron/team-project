package use_case.sort_reviews;

import entities.Category;
import entities.Review;
import java.util.List;
import java.util.Objects;


public class SortReviewsOutputData {
    private final Category category;
    private final List<Review> reviews;

    /**
     * Creates the result.
     * Additionally, it keeps its own copy of the reviews so that later changes to the caller's list doesn't
     * change the result.
     *
     * @param category the rating category the reviews are sorted by
     * @param reviews the sorted reviews, where the list empty if the truck has none
     * @throws NullPointerException if any of the arguments is {@code null}
     */
    public SortReviewsOutputData(Category category, List<Review> reviews) {
        this.category = Objects.requireNonNull(category, "category must be non-null");
        this.reviews = Objects.requireNonNull(reviews, "reviews must be non-null");
    }

    /**
     * Returns the category the reviews were sorted by.
     *
     * @return the rating category
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Returns the sorted reviews.
     *
     * @return an unmodifiable list of reviews; empty if the truck has none
     */
    public List<Review> getReviews() {
        return reviews;
    }
}