package use_case.post_review;

import java.time.LocalDateTime;

/** Confirmation returned after a review is saved. */
public record PostReviewOutputData(String truckName, LocalDateTime timePosted, boolean updated) {
}
