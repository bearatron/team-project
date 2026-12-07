package view;

import interface_adapter.review_summary.ReviewSummaryController;
import interface_adapter.review_summary.ReviewSummaryState;
import interface_adapter.review_summary.ReviewSummaryViewModel;
import interface_adapter.review_summary.ReviewSummaryViewModelListener;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

/**
 * The view for a food truck's AI review summary. It sits above the reviews table in the
 * Reviews tab. The summary is only generated when the user clicks Generate summary.
 */
public class ReviewSummaryView extends JPanel implements ReviewSummaryViewModelListener {
    static final String HINT = "Click Generate summary for an AI overview of this truck's reviews.";
    static final String LOADING = "Summarizing reviews…";
    static final String UNAVAILABLE = "Summary unavailable right now. Please try again later.";

    private static final int PADDING = 16;
    private static final int GAP = 8;
    private static final Color MUTED_TEXT = new Color(110, 110, 110);
    private static final Color DIVIDER = new Color(220, 220, 220);

    private final ReviewSummaryViewModel viewModel;
    private ReviewSummaryController controller;
    /** The truck being shown, or the empty string if none. */
    private String truckName = "";

    private final JButton generateButton = new JButton("Generate summary");
    private final JTextArea summaryArea = new JTextArea();

    /**
     * Creates the Review Summary view.
     *
     * @param viewModel the Review Summary view model
     */
    public ReviewSummaryView(ReviewSummaryViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        final JLabel heading = new JLabel("Review summary");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD));

        generateButton.addActionListener(event -> generateSummary());

        final JPanel header = new JPanel(new BorderLayout(GAP, 0));
        header.add(heading, BorderLayout.WEST);
        header.add(generateButton, BorderLayout.EAST);

        summaryArea.setEditable(false);
        summaryArea.setFocusable(false);
        summaryArea.setOpaque(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBorder(BorderFactory.createEmptyBorder());
        summaryArea.setFont(UIManager.getFont("Label.font"));

        setLayout(new BorderLayout(0, GAP));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER),
                BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)));
        add(header, BorderLayout.NORTH);
        add(summaryArea, BorderLayout.CENTER);

        setTruckName("");
    }

    /**
     * Sets the controller.
     *
     * @param controller the Review Summary controller
     */
    public void setController(ReviewSummaryController controller) {
        this.controller = controller;
    }

    /**
     * Points the view at a truck and clears any summary shown, for example when another
     * truck is selected or a review changes. This doesn't generate a summary.
     *
     * @param truckName the truck being shown, or {@code null} or empty for none
     */
    public void setTruckName(String truckName) {
        this.truckName = Objects.requireNonNullElse(truckName, "");
        showMessage(HINT, true);
        generateButton.setEnabled(!this.truckName.isEmpty());
    }

    /**
     * Generates the summary of the shown truck's reviews. The use case calls the summarizer
     * over the network, so it runs off the event dispatch thread to keep the window responsive.
     */
    private void generateSummary() {
        if (controller == null || truckName.isEmpty()) {
            return;
        }
        final String requestedTruck = truckName;
        generateButton.setEnabled(false);
        showMessage(LOADING, true);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.execute(requestedTruck);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException error) {
                    Thread.currentThread().interrupt();
                    showResult(requestedTruck, null, UNAVAILABLE);
                } catch (ExecutionException error) {
                    // For example, the database couldn't be read
                    showResult(requestedTruck, null, UNAVAILABLE);
                }
            }
        }.execute();
    }

    @Override
    public void stateChanged() {
        // The presenter runs on the background thread, so read the state now and
        // update the components on the event dispatch thread
        final ReviewSummaryState state = viewModel.getState();
        final String stateTruck = state.getTruckName();
        final String summary = state.getSummary();
        final String error = state.getError();
        if (SwingUtilities.isEventDispatchThread()) {
            showResult(stateTruck, summary, error);
        } else {
            SwingUtilities.invokeLater(() -> showResult(stateTruck, summary, error));
        }
    }

    /**
     * Shows a summary or an error, unless it's for a truck that's no longer shown.
     *
     * @param resultTruck the truck the result is for
     * @param summary the summary, or {@code null} if there's an error
     * @param error the error, or {@code null} if there's a summary
     */
    private void showResult(String resultTruck, String summary, String error) {
        if (!truckName.equals(resultTruck)) {
            return;
        }
        if (summary != null) {
            showMessage(summary, false);
        } else {
            showMessage(Objects.requireNonNullElse(error, UNAVAILABLE), true);
        }
        generateButton.setEnabled(true);
    }

    private void showMessage(String text, boolean muted) {
        summaryArea.setText(text);
        summaryArea.setForeground(muted ? MUTED_TEXT : UIManager.getColor("Label.foreground"));
    }
}
