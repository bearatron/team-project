package view;

import entities.Category;
import interface_adapter.post_review.PostReviewController;
import interface_adapter.post_review.PostReviewState;
import interface_adapter.post_review.PostReviewViewModel;
import interface_adapter.post_review.PostReviewViewModelListener;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;

/** Swing card for submitting a food truck review. */
public class PostReviewView extends JPanel implements PostReviewViewModelListener {
    private static final int TEXT_ROWS = 6;
    private static final String[] SCORE_OPTIONS = {"Select", "1", "2", "3", "4", "5"};

    private final PostReviewViewModel viewModel;
    private final JComboBox<String> truckNameField;
    private final Map<Category, JComboBox<String>> ratingFields = new EnumMap<>(Category.class);
    private final JTextArea textField = new JTextArea(TEXT_ROWS, 24);
    private final JLabel messageLabel = new JLabel(" ");
    private PostReviewController controller;

    /**
     * Creates the review form.
     *
     * @param viewModel state for the review card
     * @param truckNames known truck names to offer in the selector
     */
    public PostReviewView(PostReviewViewModel viewModel, List<String> truckNames) {
        this.viewModel = viewModel;
        viewModel.addListener(this);
        truckNameField = new JComboBox<>(truckNames.toArray(String[]::new));
        truckNameField.setEditable(true);

        final JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Food truck:"));
        form.add(truckNameField);
        addRatingField(form, Category.OVERALL, "Overall:");
        addRatingField(form, Category.SERVICE, "Service:");
        addRatingField(form, Category.FOOD_QUALITY, "Food quality:");
        addRatingField(form, Category.VALUE_FOR_MONEY, "Value for money:");
        form.add(new JLabel("Review (optional):"));

        ((AbstractDocument) textField.getDocument()).setDocumentFilter(
                new MaxLengthDocumentFilter(1000));
        textField.setLineWrap(true);
        textField.setWrapStyleWord(true);
        form.add(new JScrollPane(textField));

        final JButton submitButton = new JButton("Post review");
        submitButton.addActionListener(event -> submitReview());
        final JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.add(messageLabel, BorderLayout.CENTER);
        footer.add(submitButton, BorderLayout.SOUTH);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(new JLabel("Post a review", JLabel.CENTER), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Connects this view to its controller.
     *
     * @param postReviewController review submission action
     */
    public void setController(PostReviewController postReviewController) {
        controller = postReviewController;
    }

    private void addRatingField(JPanel form, Category category, String label) {
        form.add(new JLabel(label));
        final JComboBox<String> scoreField = new JComboBox<>(SCORE_OPTIONS);
        ratingFields.put(category, scoreField);
        form.add(scoreField);
    }

    private void submitReview() {
        if (controller == null) {
            return;
        }
        final Map<Category, Integer> ratings = new EnumMap<>(Category.class);
        for (Map.Entry<Category, JComboBox<String>> entry : ratingFields.entrySet()) {
            final String selected = (String) entry.getValue().getSelectedItem();
            if (selected != null && !selected.equals("Select")) {
                ratings.put(entry.getKey(), Integer.parseInt(selected));
            }
        }
        controller.execute((String) truckNameField.getEditor().getItem(), ratings,
                textField.getText());
    }

    @Override
    public void stateChanged() {
        final PostReviewState state = viewModel.getState();
        messageLabel.setText(state.getMessage() == null ? " " : state.getMessage());
        messageLabel.setForeground(state.isError() ? Color.RED : new Color(0, 112, 54));
        if (!state.isError()) {
            textField.setText("");
            for (JComboBox<String> scoreField : ratingFields.values()) {
                scoreField.setSelectedIndex(0);
            }
        }
    }
}
