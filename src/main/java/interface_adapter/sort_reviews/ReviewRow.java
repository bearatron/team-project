package interface_adapter.sort_reviews;

import entities.User;

import java.time.LocalDateTime;

/**
 * One review that is to be shown on the screen, where every field is display text.
 */
public class ReviewRow {
    private final String author;
    private final String score;
    private final String text;
    private final String posted;
    private final LocalDateTime timePosted;


    /**
     * Creates the row.
     *
     * @param author the author of the review's name
     * @param score the score that the reviewer gives
     * @param text the optional review text
     * @param posted the date that the review was posted.
     */

    public ReviewRow(String author, String score, String text, String posted, LocalDateTime timePosted) {
        this.author = author;
        this.score = score;
        this.text = text;
        this.posted = posted;
        this.timePosted = timePosted;
    }

    public String getAuthor() {
        return author;
    }

    public String getScore() {
        return score;
    }

    public String getText() {
        return text;
    }

    public String getPosted() {
        return posted;
    }

    public LocalDateTime getTimePosted() {
        return timePosted;
    }
}
