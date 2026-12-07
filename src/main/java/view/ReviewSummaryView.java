package view;

import interface_adapter.review_summary.ReviewSummaryController;
import interface_adapter.review_summary.ReviewSummaryState;
import interface_adapter.review_summary.ReviewSummaryViewModel;
import interface_adapter.review_summary.ReviewSummaryViewModelListener;

import java.awt.*;
import java.util.Objects;
import javax.swing.*;

/**
 * The view for review summaries.
 */
public class ReviewSummaryView extends JPanel implements ReviewSummaryViewModelListener {

    private final ReviewSummaryViewModel viewModel;
    private ReviewSummaryController controller;

    private final JTextArea summaryArea = new JTextArea();

    private static final int PADDING = 16;

    /**
     * Creates the Review Summary view.
     *
     * @param viewModel the Review Summary view model
     */
    public ReviewSummaryView(ReviewSummaryViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(summaryArea, BorderLayout.CENTER);
    }

    /**
     * Loads the review summary for the given truck.
     *
     * @param truckName the name of the truck to summarize its reviews.
     */
    public void loadSummary(String truckName) {
        if (controller != null) {
            controller.execute(truckName);
        }
    }

    /**
     * Sets the controller.
     *
     * @param controller the Review Summary controller
     */
    public void setController(ReviewSummaryController controller) {
        this.controller = controller;
    }

    @Override
    public void stateChanged() {
        final ReviewSummaryState state = viewModel.getState();
        final String summary = state.getSummary();

        summaryArea.setText(Objects.requireNonNullElse(summary, "Summary Review unavailable"));
    }
}
