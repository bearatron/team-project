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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import use_case.import_google_reviews.ImportGoogleReviewsInteractor;
import use_case.post_review.PostReviewInteractor;

/**
 * TEMPORARY, LOCAL TESTING ONLY - do not push or merge.
 *
 * <p>A small Swing window for trying the Post a Review, Attach Images and
 * Import Google Maps Reviews use cases by hand. It wires the real controllers,
 * interactors, presenters and view models to sample in-memory data, and uses
 * {@link DemoGoogleMapsReviewGateway} instead of the real Google Maps API.
 */
public final class ReviewTestApp {

    private static final String[] USERS = {
        "alice (reviewer)", "bob (reviewer)", "olivia (owner of Taco Truck)",
        "noah (owner, no truck)", "nobody (not signed up)",
    };
    private static final String[] TRUCKS = {"Taco Truck", "Burger Bus", "Ghost Truck (missing)"};

    private final InMemoryReviewDataAccessObject dataAccess = new InMemoryReviewDataAccessObject();
    private final JTextArea reviewsArea = new JTextArea();
    private final JComboBox<String> browseTruck = new JComboBox<>(Arrays.copyOf(TRUCKS, 2));

    private ReviewTestApp() {
        dataAccess.addUser(new User("alice", UserType.REVIEWER));
        dataAccess.addUser(new User("bob", UserType.REVIEWER));
        dataAccess.addUser(new User("olivia", UserType.OWNER));
        dataAccess.addUser(new User("noah", UserType.OWNER));
        dataAccess.addTruck(new FoodTruck("Taco Truck", new Location(43.6629, -79.3957),
                List.of("Mexican"), List.of()), "olivia");
        dataAccess.addTruck(new FoodTruck("Burger Bus", new Location(43.6596, -79.3977),
                List.of("American"), List.of()), null);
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
        final ReviewTestApp app = new ReviewTestApp();
        final JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Post a review", app.buildPostReviewTab());
        tabs.addTab("Import Google reviews", app.buildImportTab());
        tabs.addTab("Browse reviews", app.buildBrowseTab());
        tabs.addChangeListener(e -> app.refreshReviews());

        final JFrame frame = new JFrame("Review use cases - local test UI (not for merging)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(tabs);
        frame.setSize(new Dimension(760, 620));
        frame.setLocationRelativeTo(null);
        return frame;
    }

    // Post a review / attach images

    private JPanel buildPostReviewTab() {
        final PostReviewViewModel viewModel = new PostReviewViewModel();
        final Path imageFolder = createImageFolder();
        final PostReviewController controller = new PostReviewController(
                new PostReviewInteractor(dataAccess, new LocalImageStorage(imageFolder),
                        new PostReviewPresenter(viewModel)));

        final JComboBox<String> user = new JComboBox<>(USERS);
        final JComboBox<String> truck = new JComboBox<>(TRUCKS);
        final Map<Category, JSpinner> spinners = new EnumMap<>(Category.class);
        final Map<Category, JCheckBox> leaveBlank = new EnumMap<>(Category.class);
        final JTextArea text = new JTextArea(4, 40);
        text.setLineWrap(true);
        final List<File> images = new ArrayList<>();
        final JLabel imageCount = new JLabel("No images attached");
        final JTextArea status = statusArea();

        final JPanel ratings = new JPanel(new GridLayout(0, 3, 8, 4));
        for (Category category : Category.values()) {
            // 0 and 6 are allowed here on purpose, to test the 1-5 validation
            final JSpinner spinner = new JSpinner(new SpinnerNumberModel(4, 0, 6, 1));
            final JCheckBox blank = new JCheckBox("leave blank");
            spinners.put(category, spinner);
            leaveBlank.put(category, blank);
            ratings.add(new JLabel(category.name()));
            ratings.add(spinner);
            ratings.add(blank);
        }

        final JButton attach = new JButton("Attach images...");
        attach.addActionListener(e -> {
            final JFileChooser chooser = new JFileChooser();
            chooser.setMultiSelectionEnabled(true);
            chooser.setFileFilter(new FileNameExtensionFilter(
                    "Images (any file is allowed, to test validation)", "png", "jpg", "jpeg"));
            chooser.setAcceptAllFileFilterUsed(true);
            if (chooser.showOpenDialog(attach) == JFileChooser.APPROVE_OPTION) {
                images.addAll(Arrays.asList(chooser.getSelectedFiles()));
                imageCount.setText(images.size() + " file(s) attached");
            }
        });
        final JButton clearImages = new JButton("Clear images");
        clearImages.addActionListener(e -> {
            images.clear();
            imageCount.setText("No images attached");
        });

        final JButton post = new JButton("Post review");
        post.addActionListener(e -> {
            final Map<Category, Integer> chosen = new EnumMap<>(Category.class);
            for (Category category : Category.values()) {
                if (!leaveBlank.get(category).isSelected()) {
                    chosen.put(category, (Integer) spinners.get(category).getValue());
                }
            }
            controller.execute(username(user), truckName(truck), chosen, text.getText(),
                    new ArrayList<>(images));
        });

        viewModel.addListener(() -> {
            final PostReviewState state = viewModel.getState();
            if (state.getErrorMessage() != null) {
                showError(status, state.getErrorMessage());
                return;
            }
            final StringBuilder message = new StringBuilder(state.getSuccessMessage());
            for (String skipped : state.getSkippedImages()) {
                message.append("\n  - skipped: ").append(skipped);
            }
            showSuccess(status, message.toString());
            text.setText(state.getText());
            images.clear();
            imageCount.setText("No images attached");
        });

        final JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(row("Logged in as:", user));
        form.add(row("Truck:", truck));
        form.add(titled("Ratings (1-5)", ratings));
        form.add(titled("Review text (optional, max 1000 characters)", new JScrollPane(text)));
        form.add(row(attach, clearImages, imageCount));
        form.add(row(post));
        form.add(Box.createVerticalStrut(6));
        form.add(new JLabel("Images are copied to: " + imageFolder));
        return page(form, status);
    }

    // Import Google Maps reviews

    private JPanel buildImportTab() {
        final ImportGoogleReviewsViewModel viewModel = new ImportGoogleReviewsViewModel();
        final ImportGoogleReviewsController controller = new ImportGoogleReviewsController(
                new ImportGoogleReviewsInteractor(dataAccess, new DemoGoogleMapsReviewGateway(),
                        new ImportGoogleReviewsPresenter(viewModel)));

        final JComboBox<String> user = new JComboBox<>(USERS);
        user.setSelectedIndex(2);
        final JComboBox<String> listing = new JComboBox<>(DemoGoogleMapsReviewGateway.LISTINGS);
        listing.setEditable(true);
        final JTextArea status = statusArea();

        final JButton importButton = new JButton("Import reviews");
        importButton.addActionListener(e ->
                controller.execute(username(user), String.valueOf(listing.getSelectedItem())));

        viewModel.addListener(() -> {
            final ImportGoogleReviewsState state = viewModel.getState();
            if (state.getErrorMessage() != null) {
                showError(status, state.getErrorMessage());
            } else {
                showSuccess(status, state.getSuccessMessage());
            }
        });

        final JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(row("Logged in as:", user));
        form.add(row("Google Maps listing:", listing));
        form.add(row(importButton));
        form.add(new JLabel("<html>Fake listings: <b>taco-truck</b> (4 reviews, 1 invalid), "
                + "<b>busy-listing</b> (7, capped at 5), <b>empty-listing</b>, "
                + "<b>service-down</b>; anything else is not found.<br>"
                + "Importing the same listing twice should skip the duplicates.</html>"));
        return page(form, status);
    }

    // Browse reviews

    private JPanel buildBrowseTab() {
        reviewsArea.setEditable(false);
        reviewsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        browseTruck.addActionListener(e -> refreshReviews());
        final JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshReviews());

        final JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(row("Truck:", browseTruck, refresh), BorderLayout.NORTH);
        panel.add(new JScrollPane(reviewsArea), BorderLayout.CENTER);
        refreshReviews();
        return panel;
    }

    private void refreshReviews() {
        final FoodTruck truck = dataAccess.getTruck(String.valueOf(browseTruck.getSelectedItem()));
        final StringBuilder out = new StringBuilder();
        if (truck == null || truck.getReviews().isEmpty()) {
            out.append("No reviews yet.");
        } else {
            for (Review review : truck.getReviews()) {
                out.append(review.getAuthorName()).append("  [").append(review.getSource())
                        .append("]  ").append(review.getTimePosted().withNano(0)).append('\n');
                out.append("  ratings: ").append(review.getRatings()).append('\n');
                if (review.getText() != null && !review.getText().isBlank()) {
                    out.append("  text:    ").append(review.getText()).append('\n');
                }
                out.append("  photos:  ").append(review.getPhotos().size()).append('\n');
                if (review.getReply() != null) {
                    out.append("  reply:   ").append(review.getReply().getText()).append('\n');
                }
                out.append('\n');
            }
        }
        reviewsArea.setText(out.toString());
        reviewsArea.setCaretPosition(0);
    }

    // Small helpers

    private static String username(JComboBox<String> box) {
        return String.valueOf(box.getSelectedItem()).split(" ")[0];
    }

    private static String truckName(JComboBox<String> box) {
        return String.valueOf(box.getSelectedItem()).replace(" (missing)", "");
    }

    private static Path createImageFolder() {
        try {
            return Files.createTempDirectory("review-test-images");
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create a temporary image folder", exception);
        }
    }

    private static JTextArea statusArea() {
        final JTextArea status = new JTextArea(5, 40);
        status.setEditable(false);
        status.setLineWrap(true);
        status.setWrapStyleWord(true);
        status.setText("Results appear here.");
        return status;
    }

    private static void showError(JTextArea status, String message) {
        status.setForeground(new Color(170, 20, 20));
        status.setText("Error: " + message);
    }

    private static void showSuccess(JTextArea status, String message) {
        status.setForeground(new Color(20, 110, 40));
        status.setText(message);
    }

    private static JPanel row(Object... parts) {
        final JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (Object part : parts) {
            if (part instanceof String label) {
                row.add(new JLabel(label));
            } else {
                row.add((java.awt.Component) part);
            }
        }
        return row;
    }

    private static JPanel titled(String title, java.awt.Component content) {
        final JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(content);
        return panel;
    }

    private static JPanel page(JPanel form, JTextArea status) {
        final JPanel page = new JPanel(new BorderLayout(8, 8));
        page.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        page.add(form, BorderLayout.NORTH);
        page.add(titled("Result", new JScrollPane(status)), BorderLayout.CENTER);
        return page;
    }
}
