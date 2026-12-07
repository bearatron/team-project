package use_case.sort_reviews;

import java.time.LocalDateTime;

/**
 * One review as the sort-reviews use case reports it, as plain values.
 *
 * @param authorName the review's author name
 * @param score the score in the sorted category, or {@code null} if the
 *     review has none
 * @param text the review text, or {@code null} if there is none
 * @param timePosted when the review was posted
 * @param replyText the text of the review
 */
public record SortedReviewData(String authorName, Integer score,
                               String text, LocalDateTime timePosted, String replyText) {}