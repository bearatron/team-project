package view;

import entities.Category;
import entities.Review;
import interface_adapter.post_review.PostReviewController;
import interface_adapter.post_review.PostReviewState;
import interface_adapter.post_review.PostReviewViewModel;
import interface_adapter.post_review.PostReviewViewModelListener;
import view.components.HoverCardPanel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.AbstractDocument;

/** Swing form for creating and editing a review, with optional photo attachments. */
public class PostReviewView extends JPanel implements PostReviewViewModelListener {
    private static final int TEXT_ROWS = 5;
    private static final int MAX_PHOTOS = 5;
    private static final long MAX_PHOTO_BYTES = 5L * 1024 * 1024;
    private static final Color TEXT = new Color(30, 34, 40);
    private static final Color MUTED = new Color(112, 119, 128);
    private static final Color STAR = new Color(245, 166, 35);
    private static final Color STAR_EMPTY = new Color(205, 210, 216);

    private final PostReviewViewModel viewModel;
    private final JComboBox<String> truckNameField;
    private final Map<Category, StarPicker> ratingFields = new EnumMap<>(Category.class);
    private final JTextArea textField = new JTextArea(TEXT_ROWS, 28);
    private final JLabel titleLabel = heading("Write a review", 23f);
    private final JLabel messageLabel = new JLabel(" ");
    private final JPanel photoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    private final List<BufferedImage> photos = new ArrayList<>();
    private final JButton submitButton = new JButton("Post review");
    private PostReviewController controller;
    private boolean editing;

    /** Creates the review form. */
    public PostReviewView(PostReviewViewModel viewModel, List<String> truckNames) {
        this.viewModel = viewModel;
        viewModel.addListener(this);
        truckNameField = new JComboBox<>(truckNames.toArray(String[]::new));
        truckNameField.setEditable(true);
        buildView();
    }

    /** Connects the form to its submission use case. */
    public void setController(PostReviewController postReviewController) {
        controller = postReviewController;
    }

    /** Clears the form and selects the requested truck. */
    public void prepareForNewReview(String truckName) {
        editing = false;
        titleLabel.setText("Write a review");
        submitButton.setText("Post review");
        truckNameField.setSelectedItem(truckName);
        textField.setText("");
        ratingFields.values().forEach(StarPicker::clear);
        photos.clear();
        renderPhotos();
        messageLabel.setText(" ");
    }

    /** Prefills the form with the reviewer's saved review. */
    public void prepareForEdit(String truckName, Review review) {
        editing = true;
        titleLabel.setText("Edit your review");
        submitButton.setText("Save changes");
        truckNameField.setSelectedItem(truckName);
        textField.setText(review.getText() == null ? "" : review.getText());
        for (Category category : Category.values()) {
            ratingFields.get(category).setValue(review.getRating(category));
        }
        photos.clear();
        for (Image image : review.getPhotos()) {
            photos.add(toBufferedImage(image));
        }
        renderPhotos();
        messageLabel.setText(" ");
    }

    private void buildView() {
        setLayout(new BorderLayout());
        setBackground(new Color(247, 248, 250));
        final JPanel content = verticalStack();
        content.setBorder(BorderFactory.createEmptyBorder(18, 20, 20, 20));
        final JPanel headingPanel = verticalStack();
        addStackItem(headingPanel, titleLabel, 4);
        addStackItem(headingPanel, muted("Share the details that help others choose."), 14);
        addStackItem(content, headingPanel, 0);

        final HoverCardPanel truckCard = new HoverCardPanel(new BorderLayout(8, 4), 14);
        truckCard.add(heading("Food truck", 14f), BorderLayout.NORTH);
        truckNameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        truckCard.add(truckNameField, BorderLayout.CENTER);
        addStackItem(content, truckCard, 10);

        final HoverCardPanel ratingsCard = new HoverCardPanel(new BorderLayout(4, 8), 14);
        ratingsCard.add(heading("Your ratings · rate each category", 14f), BorderLayout.NORTH);
        final JPanel ratings = verticalStack();
        addRatingField(ratings, Category.OVERALL, "Overall experience");
        addRatingField(ratings, Category.SERVICE, "Service");
        addRatingField(ratings, Category.FOOD_QUALITY, "Food quality");
        addRatingField(ratings, Category.VALUE_FOR_MONEY, "Value for money");
        ratingsCard.add(ratings, BorderLayout.CENTER);
        addStackItem(content, ratingsCard, 10);

        final HoverCardPanel textCard = new HoverCardPanel(new BorderLayout(6, 8), 14);
        textCard.add(heading("Your experience", 14f), BorderLayout.NORTH);
        textField.setLineWrap(true);
        textField.setWrapStyleWord(true);
        textField.setFont(textField.getFont().deriveFont(13f));
        textField.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        ((AbstractDocument) textField.getDocument()).setDocumentFilter(
                new MaxLengthDocumentFilter(1000));
        final JScrollPane textScroll = new JScrollPane(textField);
        textScroll.setPreferredSize(new Dimension(400, 112));
        textScroll.setBorder(BorderFactory.createLineBorder(new Color(225, 228, 233)));
        textCard.add(textScroll, BorderLayout.CENTER);
        textCard.add(muted("Optional · up to 1,000 characters"), BorderLayout.SOUTH);
        addStackItem(content, textCard, 10);

        final HoverCardPanel photosCard = new HoverCardPanel(new BorderLayout(6, 8), 14);
        final JPanel photoHeading = new JPanel(new BorderLayout(8, 4));
        photoHeading.setOpaque(false);
        photoHeading.add(heading("Photos", 14f), BorderLayout.WEST);
        photoHeading.add(muted("JPEG or PNG · up to 5 photos · 5 MB each"), BorderLayout.EAST);
        photosCard.add(photoHeading, BorderLayout.NORTH);
        photoPanel.setOpaque(false);
        photosCard.add(photoPanel, BorderLayout.CENTER);
        final JButton addPhotoButton = new JButton("＋  Add photos");
        addPhotoButton.addActionListener(event -> choosePhotos());
        photosCard.add(addPhotoButton, BorderLayout.SOUTH);
        addStackItem(content, photosCard, 12);

        final JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.setOpaque(false);
        messageLabel.setForeground(MUTED);
        footer.add(messageLabel, BorderLayout.CENTER);
        submitButton.setBackground(new Color(25, 129, 255));
        submitButton.setForeground(Color.WHITE);
        submitButton.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        submitButton.setFocusPainted(false);
        submitButton.addActionListener(event -> submitReview());
        footer.add(submitButton, BorderLayout.EAST);
        addStackItem(content, footer, 0);

        final JScrollPane scroll = new JScrollPane(content,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);
    }

    private void addRatingField(JPanel parent, Category category, String label) {
        final JPanel row = new JPanel(new BorderLayout(8, 4));
        row.setOpaque(false);
        row.add(muted(label), BorderLayout.WEST);
        final StarPicker picker = new StarPicker();
        ratingFields.put(category, picker);
        row.add(picker, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        addStackItem(parent, row, 4);
    }

    private void submitReview() {
        if (controller == null) {
            return;
        }
        final Map<Category, Integer> ratings = new EnumMap<>(Category.class);
        ratingFields.forEach((category, picker) -> {
            if (picker.getValue() > 0) {
                ratings.put(category, picker.getValue());
            }
        });
        final Object selectedTruck = truckNameField.getEditor().getItem();
        final List<Image> imageList = new ArrayList<>(photos);
        controller.execute(selectedTruck == null ? "" : selectedTruck.toString(), ratings,
                textField.getText(), imageList, editing);
    }

    private void choosePhotos() {
        if (photos.size() >= MAX_PHOTOS) {
            showMessage("You can attach up to " + MAX_PHOTOS + " photos.", true);
            return;
        }
        final JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Add review photos");
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileFilter(new FileNameExtensionFilter("JPEG and PNG images",
                "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File[] selectedFiles = chooser.getSelectedFiles();
        if (selectedFiles.length == 0 && chooser.getSelectedFile() != null) {
            selectedFiles = new File[] {chooser.getSelectedFile()};
        }
        for (File file : selectedFiles) {
            if (photos.size() >= MAX_PHOTOS) {
                showMessage("Only the first " + MAX_PHOTOS + " photos were added.", true);
                break;
            }
            if (file.length() > MAX_PHOTO_BYTES) {
                showMessage(file.getName() + " is larger than 5 MB.", true);
                continue;
            }
            try {
                final BufferedImage image = ImageIO.read(file);
                if (image == null) {
                    showMessage(file.getName() + " is not a readable JPEG or PNG image.", true);
                } else {
                    photos.add(image);
                }
            } catch (IOException exception) {
                showMessage(file.getName() + " could not be opened.", true);
            }
        }
        renderPhotos();
    }

    private void renderPhotos() {
        photoPanel.removeAll();
        for (int index = 0; index < photos.size(); index++) {
            final int photoIndex = index;
            final HoverCardPanel tile = new HoverCardPanel(new BorderLayout(2, 3), 4);
            tile.setPreferredSize(new Dimension(112, 104));
            final Image scaled = photos.get(index).getScaledInstance(100, 72, Image.SCALE_SMOOTH);
            final JLabel preview = new JLabel(new javax.swing.ImageIcon(scaled));
            preview.setHorizontalAlignment(JLabel.CENTER);
            tile.add(preview, BorderLayout.CENTER);
            final JButton remove = new JButton("Remove");
            remove.setBorderPainted(false);
            remove.setContentAreaFilled(false);
            remove.setForeground(new Color(130, 45, 45));
            remove.addActionListener(event -> {
                photos.remove(photoIndex);
                renderPhotos();
            });
            tile.add(remove, BorderLayout.SOUTH);
            photoPanel.add(tile);
        }
        if (photos.isEmpty()) {
            photoPanel.add(muted("Add a photo to show what you ordered."));
        }
        photoPanel.revalidate();
        photoPanel.repaint();
    }

    @Override
    public void stateChanged() {
        final PostReviewState state = viewModel.getState();
        showMessage(state.getMessage() == null ? " " : state.getMessage(), state.isError());
        if (!state.isError() && state.getMessage() != null) {
            editing = false;
            titleLabel.setText("Write a review");
            submitButton.setText("Post review");
            textField.setText("");
            ratingFields.values().forEach(StarPicker::clear);
            photos.clear();
            renderPhotos();
        }
    }

    private void showMessage(String message, boolean error) {
        messageLabel.setText(message);
        messageLabel.setForeground(error ? new Color(160, 20, 20) : new Color(20, 110, 45));
    }

    private static BufferedImage toBufferedImage(Image image) {
        if (image instanceof BufferedImage bufferedImage) {
            return bufferedImage;
        }
        final BufferedImage result = new BufferedImage(image.getWidth(null), image.getHeight(null),
                BufferedImage.TYPE_INT_ARGB);
        final Graphics2D graphics = result.createGraphics();
        try {
            graphics.drawImage(image, 0, 0, null);
        } finally {
            graphics.dispose();
        }
        return result;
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

    private static final class StarPicker extends JPanel {
        private final List<JLabel> stars = new ArrayList<>();
        private int value;

        StarPicker() {
            setLayout(new FlowLayout(FlowLayout.RIGHT, 1, 0));
            setOpaque(false);
            for (int index = 0; index < Review.MAX_SCORE; index++) {
                final int score = index + 1;
                final JLabel star = new JLabel("★");
                star.setFont(star.getFont().deriveFont(23f));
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
                stars.add(star);
                add(star);
            }
            paintStars(0);
        }

        int getValue() {
            return value;
        }

        void setValue(Integer newValue) {
            value = newValue == null ? 0 : newValue;
            paintStars(value);
        }

        void clear() {
            setValue(0);
        }

        private void paintStars(int filled) {
            for (int index = 0; index < stars.size(); index++) {
                stars.get(index).setForeground(index < filled ? STAR : STAR_EMPTY);
            }
        }
    }
}
