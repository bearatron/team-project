package use_case;

import entities.Category;
import entities.Review;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Calculates a truck's average rating in each category from its reviews.
 *
 * <p>The rules (README, "Aggregate ratings"):
 * <ul>
 *     <li>Each average is rounded to two decimal places.</li>
 *     <li>A category that no review rated has no average, which avoids dividing by zero.</li>
 *     <li>A review that did not rate a category is left out of that category's average.</li>
 *     <li>Imported reviews only count toward {@link Category#OVERALL}.</li>
 * </ul>
 */
public final class RatingAggregator {

    /** The number of decimal places an average is rounded to. */
    private static final int AVERAGE_DECIMAL_PLACES = 2;

    private RatingAggregator() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Returns the average rating in every category, in the order of {@link Category#values()}.
     *
     * @param reviews the truck's reviews
     * @return one rating per category
     */
    public static List<CategoryRating> aggregate(List<Review> reviews) {
        final List<CategoryRating> ratings = new ArrayList<>();
        for (Category category : Category.values()) {
            ratings.add(aggregate(reviews, category));
        }
        return ratings;
    }

    /**
     * Returns the average rating in one category.
     *
     * @param reviews the truck's reviews
     * @param category the category to average
     * @return the category's average and the number of ratings used
     */
    public static CategoryRating aggregate(List<Review> reviews, Category category) {
        int sum = 0;
        int count = 0;
        for (Review review : reviews) {
            final Integer score = review.getRating(category);
            final boolean counts = category == Category.OVERALL || !review.isImported();
            if (score != null && counts) {
                sum += score;
                count++;
            }
        }

        Double average = null;
        if (count > 0) {
            average = BigDecimal.valueOf(sum)
                    .divide(BigDecimal.valueOf(count), AVERAGE_DECIMAL_PLACES, RoundingMode.HALF_UP)
                    .doubleValue();
        }
        return new CategoryRating(category.name(), average, count);
    }
}
