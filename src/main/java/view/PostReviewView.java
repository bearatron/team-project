package view;

import entities.Category;
import entities.Review;
import interface_adapter.post_review.PostReviewController;
import interface_adapter.post_review.PostReviewFormData;
import interface_adapter.post_review.PostReviewState;
import interface_adapter.post_review.PostReviewViewModel;
import interface_adapter.post_review.PostReviewViewModelListener;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.text.AbstractDocument;

/** Plain Swing form for writing or editing a review for the current truck. */
public class PostReviewView extends JPanel implements PostReviewViewModelListener {
    private final PostReviewViewModel viewModel;
    private final Map<Category, JComboBox<Integer>> fields = new EnumMap<>(Category.class);
    private final JTextArea textField = new JTextArea(5, 26);
    private final JButton submitButton = new JButton("Post review");
    private final JLabel messageLabel = new JLabel(" ");
    private PostReviewController controller;
    private PostReviewFormData draft;
    private Runnable onReviewPosted = () -> { };
    private Runnable closeAction = () -> { };

    /**
     * Creates the form and listens for its initial values and submission results.
     *
     * @param viewModel the state for the review dialog
     */
    public PostReviewView(PostReviewViewModel viewModel) {
        super(new BorderLayout(8, 8));
        this.viewModel = viewModel;
        viewModel.addListener(this);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        final JPanel form = new JPanel(new GridBagLayout());
        addRating(form, 0, Category.OVERALL, "Overall");
        addRating(form, 1, Category.SERVICE, "Service");
        addRating(form, 2, Category.FOOD_QUALITY, "Food quality");
        addRating(form, 3, Category.VALUE_FOR_MONEY, "Value for money");
        textField.setLineWrap(true);
        textField.setWrapStyleWord(true);
        FormRows.addFormRow(form, 4, "Comment (optional)", new JScrollPane(textField));
        add(form, BorderLayout.CENTER);

        final JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(event -> closeAction.run());
        submitButton.addActionListener(event -> submit());
        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        actions.add(cancelButton);
        actions.add(submitButton);
        final JPanel footer = new JPanel(new BorderLayout(8, 4));
        footer.add(messageLabel, BorderLayout.NORTH);
        footer.add(actions, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Wires the submit button to its use case.
     *
     * @param controller the controller that accepts a review
     */
    public void setController(PostReviewController controller) {
        this.controller = controller;
    }

    /**
     * Sets the action to run after a successful post or edit.
     *
     * @param action closes the dialog and refreshes the reviews
     */
    public void setOnReviewPosted(Runnable action) {
        onReviewPosted = action;
    }

    /**
     * Sets the action that closes the form when Cancel is clicked.
     *
     * @param action closes the dialog without saving
     */
    public void setCloseAction(Runnable action) {
        closeAction = action;
    }

    private void addRating(JPanel form, int row, Category category, String label) {
        final JComboBox<Integer> scale = new JComboBox<>();
        for (int value = Review.MIN_SCORE; value <= Review.MAX_SCORE; value++) {
            scale.addItem(value);
        }
        scale.setSelectedIndex(-1);
        fields.put(category, scale);
        FormRows.addFormRow(form, row, label, scale);
    }

    private void submit() {
        if (controller != null && draft != null) {
            final Map<Category, Integer> ratings = new EnumMap<>(Category.class);
            fields.forEach((category, scale) -> {
                if (scale.getSelectedItem() instanceof Integer value) {
                    ratings.put(category, value);
                }
            });
            controller.execute(draft.truckName(), ratings, textField.getText(), draft.editing());
        }
    }

    @Override
    public void stateChanged() {
        final PostReviewState state = viewModel.getState();
        final String message = state.getMessage();
        messageLabel.setText(message == null ? " " : message);
        if (state.getDraft() != null) {
            draft = state.getDraft();
            fields.forEach((category, scale) -> scale.setSelectedItem(draft.ratings().get(category)));
            final AbstractDocument document = (AbstractDocument) textField.getDocument();
            document.setDocumentFilter(null);
            textField.setText(draft.text() == null ? "" : draft.text());
            document.setDocumentFilter(new MaxLengthDocumentFilter(draft.maxTextLength()));
            submitButton.setText(draft.editing() ? "Save changes" : "Post review");
        } else if (!state.isError() && message != null) {
            draft = null;
            onReviewPosted.run();
        }
    }
}
