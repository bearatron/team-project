package use_case.view_reviews;

import entities.Category;

import java.awt.Image;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * One review as returned by the View Reviews use case. It holds plain values, not entities.
 *
 * @param authorName     the display name of the reviewer
 * @param source         where the review came from (for example {@code GOOGLE_MAPS})
 * @param ratings        the score for each category the review rated
 * @param text           the review text, or {@code null} for none
 * @param photos         the attached photos (never null)
 * @param timePosted     when the review was posted
 * @param replyText      the owner's reply, or {@code null} if there is none
 * @param replyTimestamp when the owner replied, or {@code null} if there is no reply
 */
public record ViewedReviewData(String authorName, String source, Map<Category, Integer> ratings,
                               String text, List<Image> photos, LocalDateTime timePosted,
                               String replyText, LocalDateTime replyTimestamp) {

    /**
     * Copies the collections so the data cannot be changed afterward.
     */
    public ViewedReviewData {
        Objects.requireNonNull(ratings, "ratings");
        Objects.requireNonNull(photos, "photos");
        ratings = Map.copyOf(ratings);
        photos = List.copyOf(photos);
    }
}
