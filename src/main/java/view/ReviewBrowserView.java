package view;

import entities.Category;
import entities.Review;
import entities.User;
import interface_adapter.authentication.AuthenticationViewModel;
import interface_adapter.authentication.AuthenticationViewModelListener;
import interface_adapter.reviews.ReviewBrowserController;
import interface_adapter.reviews.ReviewBrowserState;
import interface_adapter.reviews.ReviewBrowserViewModel;
import interface_adapter.reviews.ReviewBrowserViewModelListener;
import view.components.HoverCardPanel;
import view.components.RefreshableCard;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;

/** Lets guests and signed-in users browse truck ratings and saved reviews. */
public class ReviewBrowserView extends JPanel implements ReviewBrowserViewModelListener,
        AuthenticationViewModelListener, RefreshableCard {
    private static final Color TEXT = new Color(30, 34, 40);
    private static final Color MUTED = new Color(112, 119, 128);
    private static final Color STAR = new Color(245, 166, 35);
    private static final Color STAR_EMPTY = new Color(205, 210, 216);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy");
    private final ReviewBrowserViewModel viewModel;
    private final AuthenticationViewModel authenticationViewModel;
    private final List<String> truckNames;
    private final JPanel pagePanel = new JPanel(new java.awt.CardLayout());
    private final JPanel truckList = verticalStack();
    private final JPanel reviewList = verticalStack();
    private final JPanel browsePage = new JPanel(new BorderLayout(0, 12));
    private final JPanel truckPage = new JPanel(new BorderLayout(0, 12));
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel truckTitle = heading("", 22f);
    private final JPanel averagesPanel = new JPanel(new java.awt.GridLayout(2, 2, 8, 6));
    private final JComboBox<String> sortField = new JComboBox<>(new String[] {
            "Newest first", "Overall rating", "Service rating", "Food quality rating",
            "Value for money rating"
    });
    private String selectedTruck;
    private ReviewBrowserController controller;
    private BiConsumer<String, Review> editReviewAction;
    private Consumer<String> writeReviewAction;

    /** Creates the review browser. */
    public ReviewBrowserView(ReviewBrowserViewModel viewModel,
                             AuthenticationViewModel authenticationViewModel,
                             List<String> truckNames) {
        this.viewModel = viewModel;
        this.authenticationViewModel = authenticationViewModel;
        this.truckNames = truckNames.stream().distinct().toList();
        viewModel.addListener(this);
        authenticationViewModel.addListener(this);
        buildBrowsePage();
        buildTruckPage();
        setLayout(new BorderLayout());
        setBackground(new Color(247, 248, 250));
        pagePanel.setOpaque(false);
        add(pagePanel, BorderLayout.CENTER);
        errorLabel.setForeground(new Color(160, 20, 20));
        add(errorLabel, BorderLayout.SOUTH);
    }

    /** Connects the view to the review loading use case. */
    public void setController(ReviewBrowserController reviewBrowserController) {
        controller = reviewBrowserController;
    }

    /** Sets the action used to prefill the post-review form. */
    public void setEditReviewAction(BiConsumer<String, Review> action) {
        editReviewAction = action;
    }

    /** Sets the action used to open a blank review form for one truck. */
    public void setWriteReviewAction(Consumer<String> action) {
        writeReviewAction = action;
    }

    @Override
    public void onShown() {
        if (controller != null) {
            controller.execute(truckNames);
        }
    }

    @Override
    public void stateChanged() {
        final ReviewBrowserState state = viewModel.getState();
        errorLabel.setText(state.getErrorMessage() == null ? " " : state.getErrorMessage());
        renderTruckList(state.getReviewsByTruck());
        if (selectedTruck != null) {
            renderTruckReviews(state.getReviewsByTruck());
        }
    }

    @Override
    public void authenticationChanged() {
        if (selectedTruck != null) {
            renderTruckReviews(viewModel.getState().getReviewsByTruck());
        }
    }

    private void buildBrowsePage() {
        browsePage.setOpaque(false);
        browsePage.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        final JPanel intro = verticalStack();
        addStackItem(intro, heading("Browse reviews", 23f), 4);
        addStackItem(intro, muted("Choose a food truck to see ratings and past reviews."), 10);
        browsePage.add(intro, BorderLayout.NORTH);
        browsePage.add(scroll(truckList), BorderLayout.CENTER);
        pagePanel.add(browsePage, "trucks");
    }

    private void buildTruckPage() {
        truckPage.setOpaque(false);
        truckPage.setBorder(BorderFactory.createEmptyBorder(14, 20, 16, 20));
        final JPanel top = verticalStack();
        final JButton backButton = new JButton("←  All food trucks");
        styleBorderless(backButton);
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.addActionListener(event -> showTruckList());
        addStackItem(top, backButton, 8);
        addStackItem(top, truckTitle, 8);
        averagesPanel.setOpaque(false);
        addStackItem(top, averagesPanel, 8);
        final JButton writeButton = new JButton("Write a review");
        stylePrimary(writeButton);
        writeButton.addActionListener(event -> {
            if (writeReviewAction != null) {
                writeReviewAction.accept(selectedTruck);
            }
        });
        final JPanel toolbar = new JPanel(new BorderLayout(8, 8));
        toolbar.setOpaque(false);
        toolbar.add(new JLabel("Past reviews"), BorderLayout.WEST);
        final JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        sortPanel.setOpaque(false);
        sortPanel.add(muted("Sort by"));
        sortPanel.add(sortField);
        toolbar.add(sortPanel, BorderLayout.CENTER);
        toolbar.add(writeButton, BorderLayout.EAST);
        addStackItem(top, toolbar, 8);
        truckPage.add(top, BorderLayout.NORTH);
        truckPage.add(scroll(reviewList), BorderLayout.CENTER);
        pagePanel.add(truckPage, "reviews");
        sortField.addActionListener(event -> renderTruckReviews(viewModel.getState()
                .getReviewsByTruck()));
    }

    private void renderTruckList(Map<String, List<Review>> reviewsByTruck) {
        truckList.removeAll();
        for (String truckName : truckNames) {
            final List<Review> reviews = reviewsByTruck.getOrDefault(truckName, List.of());
            final HoverCardPanel card = new HoverCardPanel(new BorderLayout(), 0);
            final JButton select = new JButton();
            select.setHorizontalAlignment(JButton.LEFT);
            select.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
            select.setContentAreaFilled(false);
            select.setFocusPainted(false);
            select.setOpaque(false);
            select.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    card.setHovered(true);
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    card.setHovered(false);
                }
            });
            select.setLayout(new BorderLayout(0, 6));
            select.add(heading(truckName, 16f), BorderLayout.NORTH);
            select.add(truckRatingGrid(reviews), BorderLayout.CENTER);
            select.addActionListener(event -> showTruck(truckName));
            card.add(select, BorderLayout.CENTER);
            card.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            addStackItem(truckList, card, 10);
        }
        if (truckNames.isEmpty()) {
            addStackItem(truckList, muted("No food trucks are available yet."), 0);
        }
        truckList.revalidate();
        truckList.repaint();
    }

    private JPanel truckRatingGrid(List<Review> reviews) {
        final JPanel grid = new JPanel(new java.awt.GridLayout(2, 2, 8, 3));
        grid.setOpaque(false);
        for (Category category : Category.values()) {
            final double average = average(reviews, category);
            final String score = average < 0 ? "No ratings yet"
                    : String.format(java.util.Locale.ROOT, "%.1f  %s  (%d)", average,
                    "★", ratingCount(reviews, category));
            final JLabel line = muted(categoryLabel(category) + "  " + score);
            if (average >= 0) {
                line.setText("<html>" + categoryLabel(category) + "  <font color='#f5a623'>"
                        + String.format(java.util.Locale.ROOT, "%.1f  ★", average)
                        + "</font> <font color='#737373'>(" + ratingCount(reviews, category)
                        + ")</font></html>");
            }
            grid.add(line);
        }
        return grid;
    }

    private void showTruck(String truckName) {
        selectedTruck = truckName;
        sortField.setSelectedIndex(0);
        renderTruckReviews(viewModel.getState().getReviewsByTruck());
        ((java.awt.CardLayout) pagePanel.getLayout()).show(pagePanel, "reviews");
    }

    private void showTruckList() {
        selectedTruck = null;
        ((java.awt.CardLayout) pagePanel.getLayout()).show(pagePanel, "trucks");
    }

    private void renderTruckReviews(Map<String, List<Review>> reviewsByTruck) {
        if (selectedTruck == null) {
            return;
        }
        truckTitle.setText(selectedTruck);
        final List<Review> reviews = new ArrayList<>(
                reviewsByTruck.getOrDefault(selectedTruck, List.of()));
        renderAverages(reviews);
        final int sortIndex = sortField.getSelectedIndex();
        if (sortIndex == 0) {
            reviews.sort(Comparator.comparing(Review::getTimePosted).reversed());
        } else {
            final Category category = Category.values()[sortIndex - 1];
            reviews.sort(Comparator.comparing((Review review) -> review.getRating(category),
                    Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(Review::getTimePosted, Comparator.reverseOrder()));
        }
        reviewList.removeAll();
        if (reviews.isEmpty()) {
            addStackItem(reviewList, muted("No reviews yet. Be the first to share your experience."), 8);
        } else {
            for (Review review : reviews) {
                addStackItem(reviewList, reviewCard(review), 10);
            }
        }
        reviewList.revalidate();
        reviewList.repaint();
    }

    private void renderAverages(List<Review> reviews) {
        averagesPanel.removeAll();
        for (Category category : Category.values()) {
            final double average = average(reviews, category);
            final HoverCardPanel cell = new HoverCardPanel(new BorderLayout(2, 2), 8);
            cell.add(muted(categoryLabel(category)), BorderLayout.NORTH);
            final JLabel value = heading(average < 0 ? "No ratings yet"
                    : String.format(java.util.Locale.ROOT, "%.1f  ★", average), 14f);
            if (average >= 0) {
                value.setForeground(STAR);
            }
            cell.add(value, BorderLayout.CENTER);
            final JLabel count = muted(ratingCount(reviews, category) + " ratings");
            cell.add(count, BorderLayout.SOUTH);
            averagesPanel.add(cell);
        }
        averagesPanel.revalidate();
        averagesPanel.repaint();
    }

    private JPanel reviewCard(Review review) {
        final HoverCardPanel card = new HoverCardPanel(new BorderLayout(0, 9), 12);
        final JPanel header = new JPanel(new BorderLayout(8, 4));
        header.setOpaque(false);
        header.add(heading(review.getAuthorName(), 14f), BorderLayout.WEST);
        header.add(muted(DATE_FORMAT.format(review.getTimePosted())), BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        final JPanel content = verticalStack();
        final JPanel ratings = new JPanel(new java.awt.GridLayout(2, 2, 6, 4));
        ratings.setOpaque(false);
        for (Category category : Category.values()) {
            final Integer score = review.getRating(category);
            if (score != null) {
                ratings.add(ratingLine(category, score));
            }
        }
        addStackItem(content, ratings, review.getText() == null ? 0 : 8);
        if (review.getText() != null && !review.getText().isBlank()) {
            final JTextArea body = new JTextArea(review.getText());
            body.setEditable(false);
            body.setLineWrap(true);
            body.setWrapStyleWord(true);
            body.setOpaque(false);
            body.setBorder(null);
            body.setFont(new JLabel().getFont().deriveFont(13f));
            body.setForeground(TEXT);
            body.setRows(Math.min(5, Math.max(2, review.getText().length() / 58 + 1)));
            addStackItem(content, body, 8);
        }
        if (!review.getPhotos().isEmpty()) {
            final JPanel photos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            photos.setOpaque(false);
            for (Image image : review.getPhotos()) {
                final Image scaled = image.getScaledInstance(132, 96, Image.SCALE_SMOOTH);
                final JLabel photo = new JLabel(new ImageIcon(scaled));
                photo.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 232)));
                photos.add(photo);
            }
            addStackItem(content, photos, 8);
        }
        if (review.getReply() != null) {
            final JPanel reply = new JPanel(new BorderLayout(4, 3));
            reply.setOpaque(true);
            reply.setBackground(new Color(246, 248, 251));
            reply.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            reply.add(heading("Owner reply", 12f), BorderLayout.NORTH);
            final JLabel replyText = new JLabel("<html>" + escapeHtml(review.getReply().getText())
                    + "</html>");
            replyText.setForeground(TEXT);
            reply.add(replyText, BorderLayout.CENTER);
            addStackItem(content, reply, 0);
        }
        card.add(content, BorderLayout.CENTER);

        final User currentUser = authenticationViewModel.getCurrentUser();
        if (currentUser != null && review.isAuthoredBy(currentUser)) {
            final JButton editButton = new JButton("Edit your review");
            styleBorderless(editButton);
            editButton.setHorizontalAlignment(JButton.LEFT);
            editButton.addActionListener(event -> {
                if (editReviewAction != null) {
                    editReviewAction.accept(selectedTruck, review);
                }
            });
            card.add(editButton, BorderLayout.SOUTH);
        }
        card.installHoverTracking();
        return card;
    }

    private static JPanel ratingLine(Category category, int score) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        row.setOpaque(false);
        final JLabel categoryName = muted(categoryLabel(category));
        categoryName.setPreferredSize(new Dimension(104, categoryName.getPreferredSize().height));
        row.add(categoryName);
        final JLabel stars = new JLabel("★".repeat(score) + "☆".repeat(5 - score));
        stars.setForeground(STAR);
        row.add(stars);
        return row;
    }

    private static double average(List<Review> reviews, Category category) {
        final int[] totalAndCount = new int[2];
        for (Review review : reviews) {
            final Integer rating = review.getRating(category);
            if (rating != null) {
                totalAndCount[0] += rating;
                totalAndCount[1]++;
            }
        }
        return totalAndCount[1] == 0 ? -1 : (double) totalAndCount[0] / totalAndCount[1];
    }

    private static int ratingCount(List<Review> reviews, Category category) {
        return (int) reviews.stream().filter(review -> review.getRating(category) != null).count();
    }

    private static String categoryLabel(Category category) {
        return switch (category) {
            case OVERALL -> "Overall";
            case SERVICE -> "Service";
            case FOOD_QUALITY -> "Food quality";
            case VALUE_FOR_MONEY -> "Value for money";
        };
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static JPanel scroll(JPanel content) {
        final JScrollPane scroll = new JScrollPane(content,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        final JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private static JPanel verticalStack() {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        return panel;
    }

    private static void addStackItem(JPanel stack, Component child, int gap) {
        if (child instanceof javax.swing.JComponent swingComponent) {
            swingComponent.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        stack.add(child);
        if (gap > 0) {
            stack.add(Box.createVerticalStrut(gap));
        }
    }

    private static JLabel heading(String text, float size) {
        final JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, size));
        label.setForeground(TEXT);
        return label;
    }

    private static JLabel muted(String text) {
        final JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(label.getFont().deriveFont(12f));
        return label;
    }

    private static void styleBorderless(JButton button) {
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setForeground(new Color(25, 105, 200));
    }

    private static void stylePrimary(JButton button) {
        button.setBackground(new Color(25, 129, 255));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        button.setFocusPainted(false);
    }
}
