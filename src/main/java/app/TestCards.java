package app;

import com.formdev.flatlaf.FlatClientProperties;
import entities.Category;
import entities.FoodTruck;
import entities.MenuItem;
import entities.PriceRange;
import entities.Review;
import interface_adapter.import_google_reviews.ImportGoogleReviewsController;
import interface_adapter.import_google_reviews.ImportGoogleReviewsState;
import interface_adapter.import_google_reviews.ImportGoogleReviewsViewModel;
import interface_adapter.post_review.PostReviewController;
import interface_adapter.post_review.PostReviewState;
import interface_adapter.post_review.PostReviewViewModel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.Scrollable;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * TEMPORARY TEST UI (part of ReviewTestApp; not meant to be merged as-is).
 *
 * <p>The cards shown in Ethan's details pane for
 * the review use cases, laid out like the README mockup.
 */
final class TestCards {

    private TestCards() {
    }

    /** The names of the cards in the details pane, like each view model's VIEW_NAME. */
    static final class Views {
        static final String TRUCK_LIST = "truck list";
        static final String TRUCK_OVERVIEW = "truck overview";
        static final String TRUCK_MENU = "truck menu";
        static final String TRUCK_REVIEWS = PostReviewViewModel.VIEW_NAME;
        static final String EDIT_TRUCK = ImportGoogleReviewsViewModel.VIEW_NAME;

        private Views() {
        }
    }

    /** Something that can be refreshed when it is about to be shown. */
    interface Card {
        JComponent component();

        void refresh();
    }

    // Browse Food Trucks (no truck selected)

    static final class TruckListCard implements Card {
        private final TestSession session;
        private final Consumer<String> selectTruck;
        private final JPanel list = TestUi.stack();
        private final JPanel root = new JPanel(new BorderLayout());

        TruckListCard(TestSession session, Consumer<String> selectTruck) {
            this.session = session;
            this.selectTruck = selectTruck;
            final JPanel top = TestUi.stack();
            TestUi.add(top, TestUi.heading("Browse Food Trucks", 22f), 4);
            TestUi.add(top, TestUi.muted("Pick a truck here or on the map."), 14);
            root.setBorder(BorderFactory.createEmptyBorder(8, 20, 16, 20));
            root.add(top, BorderLayout.NORTH);
            root.add(scroll(list), BorderLayout.CENTER);
        }

        @Override
        public JComponent component() {
            return root;
        }

        @Override
        public void refresh() {
            list.removeAll();
            if (session.truckNameById.isEmpty()) {
                TestUi.add(list, TestUi.emptyMessage("No trucks yet"), 0);
            }
            session.truckNameById.forEach((id, name) -> {
                final FoodTruck truck = session.dataAccess.getTruck(name);
                final double overall = TestUi.average(truck.getReviews(), Category.OVERALL);
                final String rating = overall < 0 ? "No reviews yet"
                        : String.format("%.1f %s  (%d reviews)", overall, TestUi.FULL_STAR,
                        truck.getReviews().size());
                final JButton button = new JButton("<html><b>" + name
                        + "</b><br><font color='#737373'>"
                        + String.join(", ", truck.getCuisineType()) + "  ·  " + rating
                        + "</font></html>");
                button.setHorizontalAlignment(JButton.LEFT);
                button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
                button.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 12; margin: 8,12,8,12; borderColor: #dedede; background: #ffffff");
                button.addActionListener(e -> selectTruck.accept(id));
                TestUi.add(list, button, 10);
            });
            list.revalidate();
            list.repaint();
        }
    }

    // Shared truck page: title and Overview / Menu / Reviews tabs

    abstract static class TruckPageCard implements Card {
        final TestSession session;
        private final JLabel title = TestUi.heading("", 22f);
        private final JPanel root = new JPanel(new BorderLayout(0, 10));
        private final JButton editMyTruck = new JButton("Edit my truck");

        TruckPageCard(TestSession session, String activeTab,
                      Consumer<String> navigate, Runnable showAllTrucks) {
            this.session = session;
            final JButton back = new JButton("← All trucks");
            back.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                    FlatClientProperties.BUTTON_TYPE_BORDERLESS);
            back.addActionListener(e -> showAllTrucks.run());

            final JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            tabs.setOpaque(false);
            final ButtonGroup group = new ButtonGroup();
            for (Object[] tab : new Object[][] {
                {"Overview", Views.TRUCK_OVERVIEW},
                {"Menu", Views.TRUCK_MENU},
                {"Reviews", Views.TRUCK_REVIEWS},
            }) {
                final JToggleButton button =
                        new JToggleButton((String) tab[0], tab[1].equals(activeTab));
                button.putClientProperty(FlatClientProperties.BUTTON_TYPE,
                        FlatClientProperties.BUTTON_TYPE_TAB);
                button.addActionListener(e -> navigate.accept((String) tab[1]));
                group.add(button);
                tabs.add(button);
            }
            if (Views.EDIT_TRUCK.equals(activeTab)) {
                group.clearSelection();
            }

            editMyTruck.addActionListener(e -> navigate.accept(Views.EDIT_TRUCK));
            editMyTruck.setToolTipText("Only the truck's owner sees this");
            final JPanel actions = new JPanel(new BorderLayout());
            actions.setOpaque(false);
            actions.add(back, BorderLayout.WEST);
            actions.add(editMyTruck, BorderLayout.EAST);

            final JPanel header = TestUi.stack();
            TestUi.add(header, actions, 2);
            TestUi.add(header, title, 6);
            TestUi.add(header, tabs, 0);
            root.setBorder(BorderFactory.createEmptyBorder(4, 20, 12, 20));
            root.add(header, BorderLayout.NORTH);
        }

        void setBody(JComponent body) {
            root.add(body, BorderLayout.CENTER);
        }

        @Override
        public JComponent component() {
            return root;
        }

        @Override
        public void refresh() {
            title.setText(session.selectedTruckName() == null ? "" : session.selectedTruckName());
            editMyTruck.setVisible(session.ownsSelectedTruck());
            refreshBody(session.selectedTruck());
        }

        abstract void refreshBody(FoodTruck truck);
    }

    // Food Truck Panel: Overview

    static final class OverviewCard extends TruckPageCard {
        private final JPanel body = TestUi.stack();

        OverviewCard(TestSession session, Consumer<String> navigate, Runnable back) {
            super(session, Views.TRUCK_OVERVIEW, navigate, back);
            setBody(scroll(body));
        }

        @Override
        void refreshBody(FoodTruck truck) {
            body.removeAll();
            if (truck != null) {
                final List<Review> reviews = truck.getReviews();
                final double overall = TestUi.average(reviews, Category.OVERALL);
                TestUi.add(body, TestUi.heading(overall < 0 ? "No reviews yet"
                        : String.format("%.1f stars (%d reviews)", overall, reviews.size()),
                        15f), 2);
                TestUi.add(body, TestUi.muted("<summary of reviews> (the Generate a review "
                        + "summary use case)"), 8);
                final PriceRange range = truck.getPriceRange();
                TestUi.add(body, new JLabel(String.join(", ", truck.getCuisineType())
                        + "      " + (range == null ? "No menu yet"
                        : String.format("$%.2f - $%.2f per dish", range.getMin(), range.getMax()))),
                        14);
                TestUi.add(body, TestUi.heading("Reviewer Photos", 14f), 6);
                final JPanel photos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
                photos.setOpaque(true);
                photos.setBackground(java.awt.Color.WHITE);
                for (Review review : reviews) {
                    for (Image photo : review.getPhotos()) {
                        photos.add(TestUi.thumbnail(photo, 110, 82));
                    }
                }
                if (photos.getComponentCount() == 0) {
                    photos.add(TestUi.muted("No reviewer photos yet"));
                }
                photos.setBorder(TestUi.outline(6));
                TestUi.add(body, photos, 0);
            }
            body.revalidate();
            body.repaint();
        }
    }

    // Food Truck Panel: Menu

    static final class MenuCard extends TruckPageCard {
        private final JPanel body = TestUi.stack();

        MenuCard(TestSession session, Consumer<String> navigate, Runnable back) {
            super(session, Views.TRUCK_MENU, navigate, back);
            setBody(scroll(body));
        }

        @Override
        void refreshBody(FoodTruck truck) {
            body.removeAll();
            if (truck != null) {
                if (truck.getMenu().isEmpty()) {
                    TestUi.add(body, TestUi.emptyMessage("No menu items yet"), 0);
                }
                for (MenuItem item : truck.getMenu()) {
                    final JPanel row = new JPanel(new BorderLayout());
                    row.setOpaque(false);
                    row.add(new JLabel(item.getName()), BorderLayout.WEST);
                    row.add(new JLabel(String.format("$%.2f", item.getPrice())), BorderLayout.EAST);
                    row.setMaximumSize(new Dimension(380, 26));
                    TestUi.add(body, row, 4);
                }
            }
            body.revalidate();
            body.repaint();
        }
    }

    // Food Truck Panel: View Reviews and Add Review

    static final class ReviewsCard extends TruckPageCard {
        private static final String LIST = "list";
        private static final String FORM = "form";

        private final CardLayout inner = new CardLayout();
        private final JPanel innerPanel = new JPanel(inner);
        private final JPanel entries = TestUi.stack();
        private final TestUi.Banner listBanner = new TestUi.Banner();
        private final TestUi.Banner formBanner = new TestUi.Banner();
        private final Map<Category, TestUi.StarPicker> pickers = new EnumMap<>(Category.class);
        private final JTextArea text = new JTextArea(5, 28);
        private final List<File> files = new ArrayList<>();
        private final JPanel previews = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

        ReviewsCard(TestSession session, Consumer<String> navigate, Runnable back,
                    PostReviewController controller, PostReviewViewModel viewModel) {
            super(session, Views.TRUCK_REVIEWS, navigate, back);
            innerPanel.setOpaque(false);
            innerPanel.add(buildList(), LIST);
            innerPanel.add(buildForm(controller), FORM);
            setBody(innerPanel);

            viewModel.addListener(() -> {
                final PostReviewState state = viewModel.getState();
                if (state.getErrorMessage() != null) {
                    formBanner.error(state.getErrorMessage());
                    return;
                }
                final StringBuilder message = new StringBuilder(state.getSuccessMessage());
                for (String skipped : state.getSkippedImages()) {
                    message.append("<br>Skipped: ").append(skipped);
                }
                resetForm();
                listBanner.success(message.toString());
                refresh();
                inner.show(innerPanel, LIST);
            });
            session.addListener(() -> {
                listBanner.clear();
                resetForm();
                inner.show(innerPanel, LIST);
            });
        }

        private JComponent buildList() {
            final JButton addReview = TestUi.primary("Add review");
            addReview.addActionListener(e -> {
                listBanner.clear();
                inner.show(innerPanel, FORM);
            });
            final JPanel titleRow = new JPanel(new BorderLayout());
            titleRow.setOpaque(false);
            titleRow.add(TestUi.heading("Reviews", 17f), BorderLayout.WEST);
            titleRow.add(addReview, BorderLayout.EAST);

            final JPanel top = TestUi.stack();
            TestUi.add(top, titleRow, 8);
            TestUi.add(top, listBanner, 8);

            final JPanel list = new JPanel(new BorderLayout());
            list.setOpaque(false);
            list.add(top, BorderLayout.NORTH);
            list.add(scroll(entries), BorderLayout.CENTER);
            return list;
        }

        private JComponent buildForm(PostReviewController controller) {
            final JPanel ratings = TestUi.stack();
            for (Category category : Category.values()) {
                final TestUi.StarPicker picker = new TestUi.StarPicker();
                pickers.put(category, picker);
                final JLabel name = new JLabel(TestUi.label(category));
                final Dimension nameSize = new Dimension(130, name.getPreferredSize().height);
                name.setPreferredSize(nameSize);
                name.setMinimumSize(nameSize);
                name.setMaximumSize(nameSize);
                TestUi.add(ratings, TestUi.row(6, name, picker), 2);
            }
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            final JScrollPane textScroll = new JScrollPane(text);
            textScroll.setBorder(TestUi.outline(4));
            textScroll.setPreferredSize(new Dimension(300, 110));
            previews.setOpaque(false);

            final JButton upload = new JButton("Upload photos");
            upload.addActionListener(e -> choosePhotos(upload));
            final JButton clear = new JButton("Clear photos");
            clear.addActionListener(e -> {
                files.clear();
                showPreviews();
            });
            final JButton post = TestUi.primary("Post review");
            post.addActionListener(e -> {
                formBanner.clear();
                final Map<Category, Integer> chosen = new EnumMap<>(Category.class);
                pickers.forEach((category, picker) -> {
                    if (picker.getValue() > 0) {
                        chosen.put(category, picker.getValue());
                    }
                });
                controller.execute(session.getUsername(), session.selectedTruckName(), chosen,
                        text.getText(), new ArrayList<>(files));
            });
            final JButton cancel = new JButton("Cancel");
            cancel.addActionListener(e -> {
                resetForm();
                inner.show(innerPanel, LIST);
            });

            final JPanel form = TestUi.stack();
            TestUi.add(form, TestUi.heading("Add a review", 17f), 6);
            TestUi.add(form, formBanner, 8);
            TestUi.add(form, TestUi.muted("Rate every category (click a star):"), 4);
            TestUi.add(form, ratings, 10);
            TestUi.add(form, TestUi.muted("Write a review... (optional, max 1000 characters)"), 4);
            TestUi.add(form, textScroll, 8);
            TestUi.add(form, previews, 6);
            TestUi.add(form, TestUi.row(8, upload, clear), 10);
            TestUi.add(form, TestUi.row(8, post, cancel), 0);
            final JPanel holder = new JPanel(new BorderLayout());
            holder.setOpaque(false);
            holder.add(form, BorderLayout.NORTH);
            return scroll(holder);
        }

        private void choosePhotos(Component parent) {
            final JFileChooser chooser = new JFileChooser();
            chooser.setMultiSelectionEnabled(true);
            chooser.setDialogTitle("Upload photos (any file is allowed, to test the checks)");
            chooser.addChoosableFileFilter(
                    new FileNameExtensionFilter("JPEG or PNG images", "jpg", "jpeg", "png"));
            if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
                files.addAll(Arrays.asList(chooser.getSelectedFiles()));
                showPreviews();
            }
        }

        private void showPreviews() {
            previews.removeAll();
            for (File file : files) {
                previews.add(preview(file));
            }
            previews.revalidate();
            previews.repaint();
        }

        private void resetForm() {
            pickers.values().forEach(picker -> picker.setValue(0));
            text.setText("");
            files.clear();
            showPreviews();
            formBanner.clear();
        }

        @Override
        void refreshBody(FoodTruck truck) {
            entries.removeAll();
            if (truck != null) {
                TestUi.add(entries, averages(truck.getReviews()), 10);
                if (truck.getReviews().isEmpty()) {
                    TestUi.add(entries, TestUi.emptyMessage("No reviews yet. Be the first!"), 0);
                }
                final List<Review> newestFirst = new ArrayList<>(truck.getReviews());
                newestFirst.sort((a, b) -> b.getTimePosted().compareTo(a.getTimePosted()));
                for (Review review : newestFirst) {
                    TestUi.add(entries, entry(review), 10);
                }
            }
            entries.revalidate();
            entries.repaint();
            javax.swing.SwingUtilities.invokeLater(
                    () -> entries.scrollRectToVisible(new Rectangle(0, 0, 1, 1)));
        }

        private static JComponent averages(List<Review> reviews) {
            final JPanel grid = new JPanel(new GridLayout(0, 1, 0, 2));
            grid.setOpaque(false);
            for (Category category : Category.values()) {
                final double average = TestUi.average(reviews, category);
                final JLabel name = new JLabel(TestUi.label(category));
                name.setPreferredSize(new Dimension(110, name.getPreferredSize().height));
                final JComponent value = average < 0 ? TestUi.muted("no ratings")
                        : TestUi.row(4, TestUi.stars((int) Math.round(average)),
                        TestUi.muted(String.format("%.1f (%d)", average,
                                TestUi.count(reviews, category))));
                grid.add(TestUi.row(6, name, value));
            }
            grid.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, TestUi.LINE),
                    BorderFactory.createEmptyBorder(0, 0, 10, 0)));
            return grid;
        }

        private static JComponent entry(Review review) {
            final JPanel card = TestUi.stack();
            card.setOpaque(true);
            card.setBackground(java.awt.Color.WHITE);
            card.setBorder(TestUi.outline(10));

            final JPanel nameRow = new JPanel(new BorderLayout());
            nameRow.setOpaque(false);
            nameRow.add(TestUi.heading(review.getAuthorName(), 13f), BorderLayout.WEST);
            nameRow.add(TestUi.muted(TestUi.timeAgo(review.getTimePosted())), BorderLayout.EAST);
            TestUi.add(card, nameRow, 4);
            if (review.getText() != null && !review.getText().isBlank()) {
                final JTextArea body = new JTextArea(review.getText());
                body.setEditable(false);
                body.setLineWrap(true);
                body.setWrapStyleWord(true);
                body.setOpaque(false);
                body.setBorder(null);
                body.setFont(new JLabel().getFont());
                TestUi.add(card, body, 6);
            }
            final JPanel ratings = new JPanel(new GridLayout(0, 2, 16, 0));
            ratings.setOpaque(false);
            review.getRatings().forEach((category, score) ->
                    ratings.add(TestUi.ratingCell(category, score)));
            if (review.isImported()) {
                ratings.add(TestUi.muted("imported from Google Maps"));
            }
            TestUi.add(card, ratings, 0);
            if (!review.getPhotos().isEmpty()) {
                final JPanel photos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
                photos.setOpaque(false);
                for (Image photo : review.getPhotos()) {
                    photos.add(TestUi.thumbnail(photo, 96, 72));
                }
                TestUi.add(card, photos, 0);
            }
            if (review.getReply() != null) {
                TestUi.add(card, TestUi.muted("Owner replied: " + review.getReply().getText()), 0);
            }
            return card;
        }

        private static JComponent preview(File file) {
            try {
                final BufferedImage image = ImageIO.read(file);
                if (image != null) {
                    final JLabel label = TestUi.thumbnail(image, 96, 72);
                    label.setToolTipText(file.getName());
                    return label;
                }
            } catch (IOException ignored) {
                // Shown as a plain box below
            }
            final JLabel label = new JLabel("<html><center>" + file.getName()
                    + "<br><font color='#a01414'>not an image</font></center></html>",
                    JLabel.CENTER);
            label.setPreferredSize(new Dimension(96, 72));
            label.setBorder(TestUi.outline(2));
            return label;
        }
    }

    // Owner View: Edit my truck (Import Google Maps reviews)

    static final class EditTruckCard extends TruckPageCard {
        private final TestUi.Banner banner = new TestUi.Banner();

        EditTruckCard(TestSession session, Consumer<String> navigate, Runnable back,
                      ImportGoogleReviewsController controller,
                      ImportGoogleReviewsViewModel viewModel) {
            super(session, Views.EDIT_TRUCK, navigate, back);
            final JComboBox<String> listing = new JComboBox<>(DemoGoogleMapsReviewGateway.LISTINGS);
            listing.setEditable(true);
            final JButton importButton = TestUi.primary("Import reviews");
            importButton.addActionListener(e -> {
                banner.clear();
                controller.execute(session.getUsername(),
                        String.valueOf(listing.getSelectedItem()));
            });
            viewModel.addListener(() -> {
                final ImportGoogleReviewsState state = viewModel.getState();
                if (state.getErrorMessage() != null) {
                    banner.error(state.getErrorMessage());
                } else {
                    banner.success(state.getSuccessMessage());
                }
            });
            session.addListener(banner::clear);

            final JPanel body = TestUi.stack();
            TestUi.add(body, TestUi.heading("Edit my truck", 17f), 2);
            TestUi.add(body, TestUi.muted("Edit details and Edit menu belong to teammates' "
                    + "use cases."), 16);
            TestUi.add(body, TestUi.heading("Import Google Maps reviews", 14f), 6);
            TestUi.add(body, TestUi.row(8, new JLabel("Listing"), listing, importButton), 8);
            TestUi.add(body, banner, 8);
            TestUi.add(body, TestUi.muted("<html>Fake listings: <b>taco-truck</b> (4 reviews, "
                    + "1 invalid), <b>busy-listing</b> (7, capped at 5), <b>empty-listing</b>, "
                    + "<b>service-down</b>; anything else is not found.<br>Importing the same "
                    + "listing twice skips duplicates. Reviews go to the truck you own.</html>"),
                    0);
            final JPanel holder = new JPanel(new BorderLayout());
            holder.setOpaque(false);
            holder.add(body, BorderLayout.NORTH);
            setBody(holder);
        }

        @Override
        void refreshBody(FoodTruck truck) {
            // Nothing to refresh; the import result is shown in the banner
        }
    }

    // Helpers

    /** A scroll pane whose content wraps to its width instead of scrolling sideways. */
    static JScrollPane scroll(JComponent content) {
        final JPanel holder = new WidthTrackingPanel();
        holder.add(content, BorderLayout.NORTH);
        final JScrollPane scroll = new JScrollPane(holder,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel() {
            super(new BorderLayout());
            setOpaque(false);
            add(Box.createVerticalGlue(), BorderLayout.CENTER);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return visible.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
