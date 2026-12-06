package interface_adapter.view_reviews;

import java.awt.Image;
import java.util.List;

/**
 * One review as the screen shows it, with every value already formatted for display.
 *
 * @param header      the author, source and date, such as "Soham - Google maps - 2026-11-01"
 * @param ratings     the category scores, for example "Overall 5/5 - Service 4/5" (empty if none)
 * @param text        the full review text (empty if none)
 * @param photos      the attached photos
 * @param replyHeader the heading of the owner's reply, or {@code null} if there is no reply
 * @param replyText   the owner's reply, or {@code null} if there is no reply
 */
public record ReviewEntry(String header, String ratings, String text, List<Image> photos,
                          String replyHeader, String replyText) {

    /**
     * Returns whether the owner has replied to this review.
     *
     * @return true if there is a reply
     */
    public boolean hasReply() {
        return replyText != null;
    }
}
