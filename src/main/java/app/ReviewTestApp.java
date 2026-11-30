package app;

import data_access.InMemoryReviewDataAccessObject;
import data_access.LocalImageStorage;
import entities.Category;
import entities.FoodTruck;
import entities.Location;
import entities.Review;
import entities.User;
import entities.UserType;
import interface_adapter.import_google_reviews.ImportGoogleReviewsController;
import interface_adapter.import_google_reviews.ImportGoogleReviewsPresenter;
import interface_adapter.import_google_reviews.ImportGoogleReviewsState;
import interface_adapter.import_google_reviews.ImportGoogleReviewsViewModel;
import interface_adapter.post_review.PostReviewController;
import interface_adapter.post_review.PostReviewPresenter;
import interface_adapter.post_review.PostReviewState;
import interface_adapter.post_review.PostReviewViewModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import use_case.import_google_reviews.ImportGoogleReviewsInteractor;
import use_case.post_review.PostReviewInteractor;

/**
 * TEMPORARY, LOCAL TESTING ONLY - do not push or merge.
 *
 * <p>A Swing window laid out like the team's UI mockup and Ethan's dual-pane
 * branch (map on the left, swappable detail cards on the right), for trying
 * the Post a Review, Attach Images and Import Google Maps Reviews use cases by
 * hand. It wires the real controllers, interactors, presenters and view models
 * to sample in-memory data. The map is a simple offline drawing (Ethan's real
 * map needs jxmapviewer and internet tiles), and Google Maps is faked by
 * {@link DemoGoogleMapsReviewGateway}.
 */
public final class ReviewTestApp {

    private static final String TRUCK_LIST = "TRUCK_LIST";
    private static final String TRUCK_OVERVIEW = "TRUCK_OVERVIEW";
    private static final String TRUCK_MENU = "TRUCK_MENU";
    private static final String TRUCK_REVIEWS = "TRUCK_REVIEWS";
    private static final String ADD_REVIEW = "ADD_REVIEW";
    private static final String EDIT_TRUCK = "EDIT_TRUCK";

    private static final Color PIN = new Color(70, 70, 70);
    private static final Color PIN_SELECTED = new Color(220, 60, 60);
    private static final Color ERROR = new Color(170, 20, 20);
    private static final Color SUCCESS = new Color(20, 110, 40);
    private static final Color MUTED = new Color(110, 110, 110);
    private static final String FULL_STAR = "★";
    private static final String EMPTY_STAR = "☆";

    /** Who the tester is "logged in" as; the login use case belongs to a teammate. */
    private static final String[] USERS = {
        "alice (reviewer)", "bob (reviewer)", "olivia (owner of The Blue Truck)",
        "noah (owner, no truck)", "nobody (not signed up)",
    };

    private final InMemoryReviewDataAccessObject dataAccess = new InMemoryReviewDataAccessObject();
    private final Map<String, double[]> truckCoordinates = new LinkedHashMap<>();
    private final Map<String, String> ownerOfTruck = new LinkedHashMap<>();
    private final Path imageFolder = createImageFolder();

    private final CardLayout detailsLayout = new CardLayout();
    private final JPanel details = new JPanel(detailsLayout);
    private final JComboBox<String> loggedInAs = new JComboBox<>(USERS);
    private final JLabel userBadge = new JLabel();
    private final MapPanel map = new MapPanel();
    private final List<Runnable> onTruckChanged = new ArrayList<>();
    private String selectedTruck;

    private ReviewTestApp() {
        dataAccess.addUser(new User("alice", UserType.REVIEWER));
        dataAccess.addUser(new User("bob", UserType.REVIEWER));
        dataAccess.addUser(new User("olivia", UserType.OWNER));
        dataAccess.addUser(new User("noah", UserType.OWNER));
        // Same trucks and coordinates as Ethan's locations.csv
        addTruck("The Blue Truck", 43.66063, -79.39705, "olivia");
        addTruck("Luchi Food Truck", 43.66090, -79.39716, null);
        addTruck("Ali's Wrap", 43.65976, -79.39668, null);
        addTruck("The Brown Truck", 43.66289, -79.39797, null);
        addTruck("Food From East", 43.66297, -79.39801, null);
        seedSampleReview();
    }

    /**
     * Opens the test window.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createFrame().setVisible(true));
    }

    /**
     * Builds the test window without showing it.
     *
     * @return the window
     */
    public static JFrame createFrame() {
        return new ReviewTestApp().buildFrame();
    }

    private JFrame buildFrame() {
        details.add(buildTruckList(), TRUCK_LIST);
        details.add(buildPlaceholder("Overview",
                "Overview belongs to \"View a truck's details\" (not part of these use cases)."),
                TRUCK_OVERVIEW);
        details.add(buildPlaceholder("Menu",
                "Menu belongs to the menu use cases (not part of these use cases)."), TRUCK_MENU);
        details.add(buildReviewsCard(), TRUCK_REVIEWS);
        details.add(buildAddReviewCard(), ADD_REVIEW);
        details.add(buildEditTruckCard(), EDIT_TRUCK);

        loggedInAs.addActionListener(e -> {
            userBadge.setText("@" + username());
            onTruckChanged.forEach(Runnable::run);
        });
        userBadge.setText("@" + username());

        final JPanel right = new JPanel(new BorderLayout());
        right.add(buildTopBar(), BorderLayout.NORTH);
        right.add(details, BorderLayout.CENTER);

        // Same split as Ethan's AppBuilder: 60% map, 40% details
        final JPanel dualPane = new JPanel(new GridBagLayout());
        final GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1.0;
        c.gridx = 0;
        c.weightx = 0.6;
        dualPane.add(map, c);
        c.gridx = 1;
        c.weightx = 0.4;
        dualPane.add(right, c);
        map.setPreferredSize(new Dimension(0, 0));
        right.setPreferredSize(new Dimension(0, 0));

        final JFrame frame = new JFrame("UofT Food Truck Finder - local review test (not for merging)");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(960, 540));
        frame.setSize(new Dimension(1180, 720));
        frame.add(dualPane);
        frame.setLocationRelativeTo(null);
        return frame;
    }

    private JPanel buildTopBar() {
        final JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bar.add(new JLabel("Testing as:"));
        bar.add(loggedInAs);
        userBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        bar.add(userBadge);
        return bar;
    }

    // Browse Food Trucks (Map View, no truck selected)

    private JPanel buildTruckList() {
        final JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        list.add(title("Browse Food Trucks"));
        list.add(Box.createVerticalStrut(12));
        for (String truck : truckCoordinates.keySet()) {
            final JButton button = new JButton(truck);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            button.setHorizontalAlignment(JButton.LEFT);
            button.addActionListener(e -> selectTruck(truck));
            list.add(button);
            list.add(Box.createVerticalStrut(8));
        }
        return list;
    }

    // Truck panel: header shared by every truck card

    private JPanel truckHeader(String activeTab) {
        final JLabel name = title("");
        onTruckChanged.add(() -> name.setText(selectedTruck == null ? "" : selectedTruck));

        final JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        for (String[] tab : new String[][] {
            {"Overview", TRUCK_OVERVIEW}, {"Menu", TRUCK_MENU}, {"Reviews", TRUCK_REVIEWS},
        }) {
            final JToggleButton button = new JToggleButton(tab[0], tab[1].equals(activeTab));
            button.addActionListener(e -> {
                button.setSelected(tab[1].equals(activeTab));
                showCard(tab[1]);
            });
            tabs.add(button);
        }

        final JButton editMyTruck = new JButton("Edit my truck");
        editMyTruck.addActionListener(e -> showCard(EDIT_TRUCK));
        onTruckChanged.add(() -> editMyTruck.setVisible(
                selectedTruck != null && username().equals(ownerOfTruck.get(selectedTruck))));
        final JButton back = new JButton("← All trucks");
        back.addActionListener(e -> {
            selectedTruck = null;
            map.repaint();
            showCard(TRUCK_LIST);
        });

        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        actions.add(back);
        actions.add(editMyTruck);

        final JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        for (JComponent part : new JComponent[] {actions, name, tabs}) {
            part.setAlignmentX(Component.LEFT_ALIGNMENT);
            header.add(part);
            header.add(Box.createVerticalStrut(6));
        }
        return header;
    }

    private JPanel buildPlaceholder(String tab, String message) {
        final JPanel card = cardFrame(truckHeader(tab.equals("Menu") ? TRUCK_MENU : TRUCK_OVERVIEW));
        final JLabel label = new JLabel(message);
        label.setForeground(MUTED);
        ((JPanel) card.getComponent(1)).add(label);
        return card;
    }

    // Food Truck Panel: View Reviews

    private JPanel buildReviewsCard() {
        final JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        final JLabel banner = new JLabel(" ");
        banner.setForeground(SUCCESS);

        final Runnable refresh = () -> {
            body.removeAll();
            final FoodTruck truck = selectedTruck == null ? null : dataAccess.getTruck(selectedTruck);
            if (truck != null) {
                body.add(averagesPanel(truck.getReviews()));
                body.add(separator());
                if (truck.getReviews().isEmpty()) {
                    body.add(muted("No reviews yet."));
                }
                final List<Review> newestFirst = new ArrayList<>(truck.getReviews());
                newestFirst.sort((a, b) -> b.getTimePosted().compareTo(a.getTimePosted()));
                for (Review review : newestFirst) {
                    body.add(reviewPanel(review));
                    body.add(separator());
                }
            }
            body.revalidate();
            body.repaint();
        };
        onTruckChanged.add(refresh);
        onTruckChanged.add(() -> banner.setText(" "));
        reviewsBanner = banner;
        refreshReviews = refresh;

        final JButton addReview = new JButton("Add review");
        addReview.addActionListener(e -> showCard(ADD_REVIEW));
        final JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.add(new JLabel(bold("Reviews", 16)), BorderLayout.WEST);
        titleRow.add(addReview, BorderLayout.EAST);

        final JPanel content = new JPanel(new BorderLayout(0, 6));
        final JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(titleRow);
        top.add(banner);
        content.add(top, BorderLayout.NORTH);
        final JPanel holder = new WidthTrackingPanel();
        holder.add(body, BorderLayout.NORTH);
        final JScrollPane scroll = new JScrollPane(holder,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        content.add(scroll, BorderLayout.CENTER);
        return cardFrame(truckHeader(TRUCK_REVIEWS), content);
    }

    private JLabel reviewsBanner;
    private Runnable refreshReviews;

    private JPanel averagesPanel(List<Review> reviews) {
        final JPanel grid = new JPanel(new java.awt.GridLayout(0, 1, 0, 2));
        for (Category category : Category.values()) {
            int total = 0;
            int count = 0;
            for (Review review : reviews) {
                final Integer score = review.getRating(category);
                if (score != null) {
                    total += score;
                    count++;
                }
            }
            final String value = count == 0 ? "no ratings yet"
                    : stars((int) Math.round((double) total / count))
                    + String.format("  %.1f (%d)", (double) total / count, count);
            grid.add(new JLabel(label(category) + ":  " + value));
        }
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        return grid;
    }

    private JPanel reviewPanel(Review review) {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        final JPanel nameRow = new JPanel(new BorderLayout());
        nameRow.add(new JLabel(bold(review.getAuthorName(), 13)), BorderLayout.WEST);
        nameRow.add(muted(timeAgo(review.getTimePosted())), BorderLayout.EAST);
        add(panel, nameRow);
        if (review.getText() != null && !review.getText().isBlank()) {
            final JTextArea text = new JTextArea(review.getText());
            text.setEditable(false);
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            text.setOpaque(false);
            text.setFont(new JLabel().getFont());
            add(panel, text);
        }
        final JPanel ratings = new JPanel(new java.awt.GridLayout(0, 2, 12, 0));
        for (Map.Entry<Category, Integer> entry : review.getRatings().entrySet()) {
            ratings.add(new JLabel(label(entry.getKey()) + "  " + stars(entry.getValue())));
        }
        add(panel, ratings);
        if (review.isImported()) {
            add(panel, muted("imported from Google Maps"));
        }
        if (!review.getPhotos().isEmpty()) {
            final JPanel photos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
            for (Image photo : review.getPhotos()) {
                photos.add(thumbnail(photo));
            }
            add(panel, photos);
        }
        if (review.getReply() != null) {
            add(panel, muted("Owner replied: " + review.getReply().getText()));
        }
        return panel;
    }

    // Food Truck Panel: Add Review (Post a review + Attach images)

    private JPanel buildAddReviewCard() {
        final PostReviewViewModel viewModel = new PostReviewViewModel();
        final PostReviewController controller = new PostReviewController(
                new PostReviewInteractor(dataAccess, new LocalImageStorage(imageFolder),
                        new PostReviewPresenter(viewModel)));

        final Map<Category, StarPicker> pickers = new EnumMap<>(Category.class);
        final JPanel ratings = new JPanel(new java.awt.GridLayout(0, 2, 12, 2));
        for (Category category : Category.values()) {
            final StarPicker picker = new StarPicker();
            pickers.put(category, picker);
            final JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            cell.add(new JLabel(label(category)));
            cell.add(picker);
            ratings.add(cell);
        }
        final JTextArea text = new JTextArea(5, 30);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        final JLabel hint = muted("<html>Write a review... (optional, max 1000 characters)<br>"
                + "Tip: click a star again to clear that rating, to test a missing one.</html>");

        final List<File> files = new ArrayList<>();
        final JPanel previews = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        final JLabel status = new JLabel(" ");
        final Runnable showPreviews = () -> {
            previews.removeAll();
            for (File file : files) {
                previews.add(filePreview(file));
            }
            previews.revalidate();
            previews.repaint();
        };

        final JButton upload = new JButton("Upload photos");
        upload.addActionListener(e -> {
            final JFileChooser chooser = new JFileChooser();
            chooser.setMultiSelectionEnabled(true);
            chooser.setDialogTitle("Any file is allowed here, to test the type and size checks");
            if (chooser.showOpenDialog(upload) == JFileChooser.APPROVE_OPTION) {
                files.addAll(Arrays.asList(chooser.getSelectedFiles()));
                showPreviews.run();
            }
        });
        final JButton clear = new JButton("Clear photos");
        clear.addActionListener(e -> {
            files.clear();
            showPreviews.run();
        });
        final JButton post = new JButton("Post review");
        post.addActionListener(e -> {
            final Map<Category, Integer> chosen = new EnumMap<>(Category.class);
            pickers.forEach((category, picker) -> {
                if (picker.getValue() > 0) {
                    chosen.put(category, picker.getValue());
                }
            });
            controller.execute(username(), selectedTruck, chosen, text.getText(),
                    new ArrayList<>(files));
        });
        final JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> showCard(TRUCK_REVIEWS));

        viewModel.addListener(() -> {
            final PostReviewState state = viewModel.getState();
            if (state.getErrorMessage() != null) {
                status.setForeground(ERROR);
                status.setText(state.getErrorMessage());
                return;
            }
            final StringBuilder message = new StringBuilder("<html>")
                    .append(state.getSuccessMessage());
            for (String skipped : state.getSkippedImages()) {
                message.append("<br><font color='#aa1414'>Skipped: ").append(skipped)
                        .append("</font>");
            }
            text.setText("");
            files.clear();
            showPreviews.run();
            pickers.values().forEach(StarPicker::reset);
            status.setText(" ");
            reviewsBanner.setText(message.append("</html>").toString());
            refreshReviews.run();
            showCard(TRUCK_REVIEWS);
        });
        onTruckChanged.add(() -> status.setText(" "));

        final JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        final JScrollPane textScroll = new JScrollPane(text);
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.add(upload);
        buttons.add(clear);
        buttons.add(post);
        buttons.add(cancel);
        for (JComponent part : new JComponent[] {
            ratings, hint, textScroll, previews, buttons, status,
        }) {
            add(form, part);
        }
        return cardFrame(truckHeader(TRUCK_REVIEWS), form);
    }

    // Owner View: Edit my truck (Import Google Maps reviews)

    private JPanel buildEditTruckCard() {
        final ImportGoogleReviewsViewModel viewModel = new ImportGoogleReviewsViewModel();
        final ImportGoogleReviewsController controller = new ImportGoogleReviewsController(
                new ImportGoogleReviewsInteractor(dataAccess, new DemoGoogleMapsReviewGateway(),
                        new ImportGoogleReviewsPresenter(viewModel)));

        final JComboBox<String> listing = new JComboBox<>(DemoGoogleMapsReviewGateway.LISTINGS);
        listing.setEditable(true);
        final JLabel status = new JLabel(" ");
        final JButton importButton = new JButton("Import reviews");
        importButton.addActionListener(e ->
                controller.execute(username(), String.valueOf(listing.getSelectedItem())));
        viewModel.addListener(() -> {
            final ImportGoogleReviewsState state = viewModel.getState();
            if (state.getErrorMessage() != null) {
                status.setForeground(ERROR);
                status.setText(state.getErrorMessage());
            } else {
                status.setForeground(SUCCESS);
                status.setText(state.getSuccessMessage());
                refreshReviews.run();
            }
        });
        onTruckChanged.add(() -> status.setText(" "));

        final JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.add(new JLabel("Google Maps listing:"));
        row.add(listing);
        row.add(importButton);

        final JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        add(form, new JLabel(bold("Edit my truck", 15)));
        add(form, muted("Editing details and the menu belong to teammates' use cases."));
        add(form, Box.createVerticalStrut(10));
        add(form, new JLabel(bold("Import Google Maps reviews", 13)));
        add(form, row);
        add(form, status);
        add(form, muted("<html>Fake listings: <b>taco-truck</b> (4 reviews, 1 invalid), "
                + "<b>busy-listing</b> (7, capped at 5), <b>empty-listing</b>, "
                + "<b>service-down</b>; anything else is not found. Importing twice skips "
                + "duplicates. Imported reviews go to <i>your</i> truck.</html>"));
        return cardFrame(truckHeader(TRUCK_OVERVIEW), form);
    }

    // Map (left pane)

    /** A simple offline stand-in for Ethan's jxmapviewer map: pins you can click. */
    private final class MapPanel extends JPanel {
        private static final int PIN_RADIUS = 9;
        private final Map<String, Point> pinPositions = new LinkedHashMap<>();
        private final List<Rectangle> labelBoxes = new ArrayList<>();

        MapPanel() {
            setBackground(new Color(232, 238, 228));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    for (Map.Entry<String, Point> pin : pinPositions.entrySet()) {
                        if (pin.getValue().distance(event.getPoint()) < PIN_RADIUS * 2.5) {
                            selectTruck(pin.getKey());
                            return;
                        }
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            drawStreets(g);
            g.setColor(MUTED);
            g.drawString("UofT St. George campus (offline sketch, not to scale)", 12, 20);

            double minLat = Double.MAX_VALUE;
            double maxLat = -Double.MAX_VALUE;
            double minLng = Double.MAX_VALUE;
            double maxLng = -Double.MAX_VALUE;
            for (double[] c : truckCoordinates.values()) {
                minLat = Math.min(minLat, c[0]);
                maxLat = Math.max(maxLat, c[0]);
                minLng = Math.min(minLng, c[1]);
                maxLng = Math.max(maxLng, c[1]);
            }
            final int margin = 80;
            pinPositions.clear();
            for (Map.Entry<String, double[]> truck : truckCoordinates.entrySet()) {
                final double[] c = truck.getValue();
                final int x = margin + (int) ((c[1] - minLng) / (maxLng - minLng)
                        * (getWidth() - 2 * margin - 120));
                final int y = margin + (int) ((maxLat - c[0]) / (maxLat - minLat)
                        * (getHeight() - 2 * margin));
                pinPositions.put(truck.getKey(), new Point(x, y));
            }
            // Draw the selected pin last so it sits on top, like Ethan's map
            labelBoxes.clear();
            pinPositions.forEach((name, p) -> {
                if (!name.equals(selectedTruck)) {
                    drawPin(g, name, p, false);
                }
            });
            if (selectedTruck != null && pinPositions.containsKey(selectedTruck)) {
                drawPin(g, selectedTruck, pinPositions.get(selectedTruck), true);
            }
            g.dispose();
        }

        private void drawStreets(Graphics2D g) {
            g.setColor(new Color(255, 255, 255));
            g.setStroke(new BasicStroke(14));
            g.drawLine(0, getHeight() / 3, getWidth(), getHeight() / 3 - 30);
            g.drawLine(getWidth() / 2, 0, getWidth() / 2 + 40, getHeight());
            g.drawLine(0, getHeight() * 3 / 4, getWidth(), getHeight() * 3 / 4 + 20);
            g.setStroke(new BasicStroke(1));
        }

        private void drawPin(Graphics2D g, String name, Point p, boolean selected) {
            final Path2D pin = new Path2D.Double();
            pin.moveTo(p.x, p.y);
            pin.lineTo(p.x - PIN_RADIUS, p.y - PIN_RADIUS * 1.6);
            pin.curveTo(p.x - PIN_RADIUS * 1.4, p.y - PIN_RADIUS * 3.4,
                    p.x + PIN_RADIUS * 1.4, p.y - PIN_RADIUS * 3.4,
                    p.x + PIN_RADIUS, p.y - PIN_RADIUS * 1.6);
            pin.closePath();
            g.setColor(selected ? PIN_SELECTED : PIN);
            g.fill(pin);
            g.setColor(Color.WHITE);
            g.fillOval(p.x - 3, p.y - PIN_RADIUS * 2 - 3, 6, 6);

            final Font font = g.getFont().deriveFont(selected ? Font.BOLD : Font.PLAIN, 12f);
            g.setFont(font);
            final int width = g.getFontMetrics().stringWidth(name) + 10;
            final int labelX = p.x + PIN_RADIUS + 4;
            int labelY = p.y - PIN_RADIUS * 3;
            final Rectangle box = new Rectangle(labelX, labelY, width, 18);
            while (labelBoxes.stream().anyMatch(other -> other.intersects(box))) {
                box.y += 22;
            }
            labelBoxes.add(box);
            if (box.y != labelY) {
                // Connect a moved label back to its pin
                g.setColor(Color.GRAY);
                g.drawLine(p.x, p.y - PIN_RADIUS * 2, labelX, box.y + 9);
            }
            labelY = box.y;
            g.setColor(Color.WHITE);
            g.fillRect(labelX, labelY, width, 18);
            g.setColor(selected ? PIN_SELECTED : Color.DARK_GRAY);
            g.drawRect(labelX, labelY, width, 18);
            g.drawString(name, labelX + 5, labelY + 13);
        }
    }

    /** Five clickable stars. Clicking the current value again clears it. */
    private static final class StarPicker extends JPanel {
        private final JLabel[] stars = new JLabel[Review.MAX_SCORE];
        private int value;

        StarPicker() {
            super(new FlowLayout(FlowLayout.LEFT, 0, 0));
            for (int i = 0; i < stars.length; i++) {
                final int score = i + 1;
                stars[i] = new JLabel(EMPTY_STAR);
                stars[i].setFont(stars[i].getFont().deriveFont(18f));
                stars[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                stars[i].addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent event) {
                        setValue(value == score ? 0 : score);
                    }
                });
                add(stars[i]);
            }
            setValue(4);
        }

        int getValue() {
            return value;
        }

        void setValue(int newValue) {
            value = newValue;
            for (int i = 0; i < stars.length; i++) {
                stars[i].setText(i < value ? FULL_STAR : EMPTY_STAR);
                stars[i].setForeground(i < value ? new Color(230, 160, 0) : MUTED);
            }
        }

        void reset() {
            setValue(4);
        }
    }

    // Navigation and helpers

    private void selectTruck(String truck) {
        selectedTruck = truck;
        map.repaint();
        onTruckChanged.forEach(Runnable::run);
        showCard(TRUCK_REVIEWS);
    }

    private void showCard(String name) {
        if (selectedTruck == null && !TRUCK_LIST.equals(name)) {
            return;
        }
        refreshReviews.run();
        detailsLayout.show(details, name);
    }

    private void addTruck(String name, double latitude, double longitude, String owner) {
        dataAccess.addTruck(new FoodTruck(name, new Location(latitude, longitude),
                List.of("Street food"), List.of()), owner);
        truckCoordinates.put(name, new double[] {latitude, longitude});
        if (owner != null) {
            ownerOfTruck.put(name, owner);
        }
    }

    private void seedSampleReview() {
        final Map<Category, Integer> ratings = new EnumMap<>(Category.class);
        ratings.put(Category.OVERALL, 5);
        ratings.put(Category.SERVICE, 4);
        ratings.put(Category.FOOD_QUALITY, 5);
        ratings.put(Category.VALUE_FOR_MONEY, 4);
        final List<Image> photos = List.of(samplePhoto(new Color(230, 140, 60)),
                samplePhoto(new Color(90, 160, 90)));
        dataAccess.getTruck("The Blue Truck").addReview(Review.fromInApp(
                new User("bob", UserType.REVIEWER), ratings, "I really enjoyed the food here!",
                photos, LocalDateTime.now().minusWeeks(3)));
    }

    private static BufferedImage samplePhoto(Color color) {
        final BufferedImage image = new BufferedImage(160, 120, BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = image.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, 160, 120);
        g.setColor(Color.WHITE);
        g.fillOval(40, 20, 80, 80);
        g.dispose();
        return image;
    }

    private String username() {
        return String.valueOf(loggedInAs.getSelectedItem()).split(" ")[0];
    }

    private static JPanel cardFrame(JPanel header, JComponent... content) {
        final JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(8, 16, 12, 16));
        card.add(header, BorderLayout.NORTH);
        if (content.length == 0) {
            final JPanel empty = new JPanel();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            card.add(empty, BorderLayout.CENTER);
        } else {
            card.add(topAligned(content[0]), BorderLayout.CENTER);
        }
        return card;
    }

    /** Keeps a form at its natural height; scroll panes still fill the space. */
    private static JComponent topAligned(JComponent content) {
        if (content instanceof JPanel panel && panel.getLayout() instanceof BoxLayout) {
            final JPanel holder = new JPanel(new BorderLayout());
            holder.add(content, BorderLayout.NORTH);
            return holder;
        }
        return content;
    }

    /** A panel whose width follows its scroll pane, so text wraps instead of scrolling. */
    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel() {
            super(new BorderLayout());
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

    private static void add(JPanel panel, Component part) {
        if (part instanceof JComponent component) {
            component.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        panel.add(part);
        panel.add(Box.createVerticalStrut(4));
    }

    private static JComponent separator() {
        final JPanel line = new JPanel();
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setPreferredSize(new Dimension(10, 1));
        line.setBackground(Color.LIGHT_GRAY);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        return line;
    }

    private static JLabel title(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        return label;
    }

    private static String bold(String text, int size) {
        return "<html><span style='font-size:" + size + "pt'><b>" + text + "</b></span></html>";
    }

    private static JLabel muted(String text) {
        final JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    private static String label(Category category) {
        return switch (category) {
            case OVERALL -> "Overall";
            case SERVICE -> "Service";
            case FOOD_QUALITY -> "Food Quality";
            case VALUE_FOR_MONEY -> "Value for Money";
        };
    }

    private static String stars(int score) {
        return FULL_STAR.repeat(score) + EMPTY_STAR.repeat(Review.MAX_SCORE - score);
    }

    private static String timeAgo(LocalDateTime time) {
        final Duration age = Duration.between(time, LocalDateTime.now());
        final long days = age.toDays();
        if (age.toMinutes() < 1) {
            return "just now";
        }
        if (age.toHours() < 1) {
            return age.toMinutes() + " minutes ago";
        }
        if (days < 1) {
            return age.toHours() + " hours ago";
        }
        if (days < 14) {
            return days + (days == 1 ? " day ago" : " days ago");
        }
        if (days < 60) {
            return days / 7 + " weeks ago";
        }
        return days / 30 + " months ago";
    }

    private static JLabel thumbnail(Image image) {
        final JLabel label = new JLabel(new ImageIcon(image.getScaledInstance(96, 72,
                Image.SCALE_SMOOTH)));
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return label;
    }

    private static JLabel filePreview(File file) {
        try {
            final BufferedImage image = ImageIO.read(file);
            if (image != null) {
                final JLabel label = thumbnail(image);
                label.setToolTipText(file.getName());
                return label;
            }
        } catch (IOException ignored) {
            // Shown as a plain file box below
        }
        final JLabel label = new JLabel("<html><center>" + file.getName()
                + "<br>(not an image)</center></html>", JLabel.CENTER);
        label.setPreferredSize(new Dimension(96, 72));
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return label;
    }

    private static Path createImageFolder() {
        try {
            return Files.createTempDirectory("review-test-images");
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create a temporary image folder", exception);
        }
    }
}
