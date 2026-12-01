package app;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.ui.FlatLineBorder;
import entities.Category;
import entities.Review;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.Border;

/**
 * TEMPORARY TEST UI (part of ReviewTestApp; not meant to be merged as-is).
 *
 * <p>Shared styling for the review test UI, kept
 * close to the clean, outlined look of the README mockup.
 */
final class TestUi {

    static final Color TEXT = new Color(30, 30, 30);
    static final Color MUTED = new Color(115, 115, 115);
    static final Color LINE = new Color(222, 222, 222);
    static final Color STAR = new Color(245, 166, 35);
    static final Color STAR_EMPTY = new Color(205, 205, 205);
    static final Color ACCENT = new Color(25, 129, 255);
    static final Color ERROR_BG = new Color(255, 236, 236);
    static final Color ERROR_FG = new Color(160, 20, 20);
    static final Color SUCCESS_BG = new Color(232, 246, 236);
    static final Color SUCCESS_FG = new Color(20, 110, 45);
    static final String FULL_STAR = "★";
    static final String EMPTY_STAR = "☆";

    private TestUi() {
    }

    static JLabel heading(String text, float size) {
        final JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, size));
        label.setForeground(TEXT);
        return label;
    }

    static JLabel muted(String text) {
        final JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    /** A thin rounded outline like the boxes in the mockup. */
    static Border outline(int padding) {
        return new FlatLineBorder(new Insets(padding, padding + 2, padding, padding + 2),
                LINE, 1f, 12);
    }

    /** A primary (filled) button. */
    static JButton primary(String text) {
        final JButton button = new JButton(text);
        button.putClientProperty(FlatClientProperties.STYLE,
                "background: #1981ff; foreground: #ffffff; borderWidth: 0; focusWidth: 0");
        return button;
    }

    /** A message strip that can show an error or a success message. */
    static final class Banner extends JLabel {
        Banner() {
            setOpaque(true);
            setVisible(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        void error(String message) {
            show(message, ERROR_BG, ERROR_FG);
        }

        void success(String message) {
            show(message, SUCCESS_BG, SUCCESS_FG);
        }

        void clear() {
            setVisible(false);
        }

        private void show(String message, Color background, Color foreground) {
            setText("<html>" + message + "</html>");
            setBackground(background);
            setForeground(foreground);
            setBorder(new FlatLineBorder(new Insets(8, 10, 8, 10), foreground, 1f, 10));
            setVisible(true);
        }
    }

    /** A vertical stack whose children are left-aligned. */
    static JPanel stack() {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        return panel;
    }

    static void add(JPanel stack, JComponent part, int gapAfter) {
        part.setAlignmentX(Component.LEFT_ALIGNMENT);
        stack.add(part);
        if (gapAfter > 0) {
            stack.add(Box.createVerticalStrut(gapAfter));
        }
    }

    /** A horizontal row that never wraps, so nothing gets pushed out of sight. */
    static JPanel row(int gap, JComponent... parts) {
        final JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                row.add(Box.createHorizontalStrut(gap));
            }
            parts[i].setAlignmentY(Component.CENTER_ALIGNMENT);
            row.add(parts[i]);
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    static String label(Category category) {
        return switch (category) {
            case OVERALL -> "Overall";
            case SERVICE -> "Service";
            case FOOD_QUALITY -> "Food Quality";
            case VALUE_FOR_MONEY -> "Value for Money";
        };
    }

    /** Read-only stars for a score, such as "★★★★☆". */
    static JLabel stars(int score) {
        final JLabel label = new JLabel("<html><font color='#f5a623'>" + FULL_STAR.repeat(score)
                + "</font><font color='#cdcdcd'>" + FULL_STAR.repeat(Review.MAX_SCORE - score)
                + "</font></html>");
        label.setFont(label.getFont().deriveFont(14f));
        return label;
    }

    /** A "Category ★★★★☆" pair. */
    static JPanel ratingCell(Category category, int score) {
        final JLabel name = new JLabel(label(category));
        name.setPreferredSize(new Dimension(110, name.getPreferredSize().height));
        return row(6, name, stars(score));
    }

    /** Average of the scores present for a category, or -1 if there are none. */
    static double average(List<Review> reviews, Category category) {
        int total = 0;
        int count = 0;
        for (Review review : reviews) {
            final Integer score = review.getRating(category);
            if (score != null) {
                total += score;
                count++;
            }
        }
        return count == 0 ? -1 : (double) total / count;
    }

    static int count(List<Review> reviews, Category category) {
        int count = 0;
        for (Review review : reviews) {
            if (review.getRating(category) != null) {
                count++;
            }
        }
        return count;
    }

    static JLabel thumbnail(Image image, int width, int height) {
        final JLabel label = new JLabel(new ImageIcon(
                image.getScaledInstance(width, height, Image.SCALE_SMOOTH)));
        label.setBorder(outline(2));
        return label;
    }

    static String timeAgo(LocalDateTime time) {
        final Duration age = Duration.between(time, LocalDateTime.now());
        final long days = age.toDays();
        if (age.toMinutes() < 1) {
            return "just now";
        }
        if (age.toHours() < 1) {
            return plural(age.toMinutes(), "minute");
        }
        if (days < 1) {
            return plural(age.toHours(), "hour");
        }
        if (days < 14) {
            return plural(days, "day");
        }
        if (days < 60) {
            return plural(days / 7, "week");
        }
        return plural(days / 30, "month");
    }

    private static String plural(long amount, String unit) {
        return amount + " " + unit + (amount == 1 ? "" : "s") + " ago";
    }

    /**
     * Five clickable stars. Hovering previews a score; pressing sets it. Starts
     * unrated, so leaving a category blank is how you test a missing rating.
     */
    static final class StarPicker extends JPanel {
        private final JLabel[] starLabels = new JLabel[Review.MAX_SCORE];
        private int value;

        StarPicker() {
            setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
            setOpaque(false);
            for (int i = 0; i < starLabels.length; i++) {
                final int score = i + 1;
                final JLabel star = new JLabel(FULL_STAR);
                star.setFont(star.getFont().deriveFont(24f));
                star.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
                star.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                star.setToolTipText(score + " out of " + Review.MAX_SCORE);
                star.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent event) {
                        setValue(score);
                    }

                    @Override
                    public void mouseEntered(MouseEvent event) {
                        paintStars(score);
                    }

                    @Override
                    public void mouseExited(MouseEvent event) {
                        paintStars(value);
                    }
                });
                starLabels[i] = star;
                add(star);
            }
            paintStars(0);
        }

        int getValue() {
            return value;
        }

        void setValue(int newValue) {
            value = newValue;
            paintStars(value);
        }

        private void paintStars(int filled) {
            for (int i = 0; i < starLabels.length; i++) {
                starLabels[i].setForeground(i < filled ? STAR : STAR_EMPTY);
            }
        }
    }

    /** Builds an empty "no content" message panel. */
    static JPanel emptyMessage(String text) {
        final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        panel.setOpaque(false);
        panel.add(muted(text));
        panel.setBorder(BorderFactory.createEmptyBorder());
        return panel;
    }

    static Map.Entry<Category, Integer> entry(Category category, int score) {
        return Map.entry(category, score);
    }
}
