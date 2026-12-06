package view;

import entities.Reply;
import interface_adapter.reply_to_review.ReplyToReviewController;
import interface_adapter.reply_to_review.ReplyToReviewState;
import interface_adapter.reply_to_review.ReplyToReviewViewModel;
import interface_adapter.reply_to_review.ReplyToReviewViewModelListener;
import interface_adapter.sort_reviews.ReviewRow;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.text.AbstractDocument;

/**
 * The view for replying to the review selected in the review table.
 */
public class ReplyToReviewView extends JPanel implements ReplyToReviewViewModelListener {
    private static final int TEXT_ROWS = 3;
    private static final int TEXT_COLUMNS = 40;
    private static final int GAP = 8;
    private static final String NO_SELECTION = "Select a review above to reply to it.";
    private static final Color SUCCESS_GREEN = new Color(0, 128, 0);

    private final ReplyToReviewViewModel viewModel;
    private ReplyToReviewController controller;
    private String username = "";
    private String truckName = "";
    private ReviewRow selectedReview;
    private Runnable onReplySaved;

    private final JLabel selectedLabel = new JLabel(NO_SELECTION);
    private final JTextArea replyArea = new JTextArea(TEXT_ROWS, TEXT_COLUMNS);
    private final JLabel messageLabel = new JLabel(" ");

    /**
     * Creates the Reply to Review view.
     *
     * @param viewModel the Reply to Review view model
     */
    public ReplyToReviewView(ReplyToReviewViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        replyArea.setLineWrap(true);
        replyArea.setWrapStyleWord(true);
        ((AbstractDocument) replyArea.getDocument())
                .setDocumentFilter(new MaxLengthDocumentFilter(Reply.MAX_REPLY_TEXT_LENGTH));

        final JButton replyButton = new JButton("Reply");
        replyButton.addActionListener(event -> onReplyClicked());

        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, GAP));
        buttons.add(replyButton);
        buttons.add(messageLabel);

        setLayout(new BorderLayout(GAP, GAP));
        setBorder(BorderFactory.createEmptyBorder(GAP, 0, 0, 0));
        add(selectedLabel, BorderLayout.NORTH);
        add(new JScrollPane(replyArea), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    /**
     * Sends the reply for the selected review to the use case.
     */
    private void onReplyClicked() {
        if (selectedReview == null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("Please select a review to reply to.");
        } else if (controller != null) {
            controller.execute(username, truckName, selectedReview.getAuthor(),
                    selectedReview.getTimePosted(), replyArea.getText());
        }
    }

    /**
     * Sets the review that a reply is written for.
     *
     * @param review the selected review, or {@code null} if none is selected
     */
    public void setSelectedReview(ReviewRow review) {
        this.selectedReview = review;
        if (review == null) {
            selectedLabel.setText(NO_SELECTION);
        } else {
            selectedLabel.setText("Replying to " + review.getAuthor()
                    + "'s review from " + review.getPosted());
            messageLabel.setText(" ");
        }
    }

    /**
     * Clears the message under the reply box.
     */
    public void clearMessage() {
        messageLabel.setText(" ");
    }

    /**
     * Sets the controller this view sends user actions to.
     *
     * @param controller the Reply to Review controller
     */
    public void setController(ReplyToReviewController controller) {
        this.controller = controller;
    }

    /**
     * Sets the logged-in user who is replying.
     *
     * @param username the logged-in user's username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Sets the name of the truck whose reviews are shown.
     *
     * @param truckName the truck's name
     */
    public void setTruckName(String truckName) {
        this.truckName = truckName;
    }

    @Override
    public void stateChanged() {
        final ReplyToReviewState state = viewModel.getState();
        if (state.getErrorMessage() != null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getErrorMessage());
        } else if (state.getSuccessMessage() != null) {
            messageLabel.setForeground(SUCCESS_GREEN);
            messageLabel.setText(state.getSuccessMessage());
            replyArea.setText("");
            if (onReplySaved != null) {
                onReplySaved.run();
            }
        } else {
            messageLabel.setText(" ");
        }
    }
    /**
     * Sets what to do after a reply has been saved, such as reloading the review table.
     *
     * @param onReplySaved the action to run
     */

    public void setOnReplySaved(Runnable onReplySaved) {
        this.onReplySaved = onReplySaved;
    }
}