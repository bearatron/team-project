package view;

import entities.Category;
import interface_adapter.sort_reviews.ReviewRow;
import interface_adapter.sort_reviews.SortReviewsController;
import interface_adapter.sort_reviews.SortReviewsState;
import interface_adapter.sort_reviews.SortReviewsViewModel;
import interface_adapter.sort_reviews.SortReviewsViewModelListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import use_case.sort_reviews.SortDirection;

/**
 * The view for sorting a food truck's reviews by a rating category.
 */
public class SortReviewsView extends JPanel implements SortReviewsViewModelListener {
    private static final int PADDING = 16;
    private static final int GAP = 8;
    private static final String HIGHEST_FIRST_LABEL = "Highest first";
    private static final String LOWEST_FIRST_LABEL = "Lowest first";
    private static final String[] COLUMNS = {"Author", "Score", "Review", "Posted"};

    private final SortReviewsViewModel viewModel;
    private SortReviewsController controller;
    private String truckName = "";

    private final JComboBox<Category> categoryPicker = new JComboBox<>(Category.values());
    private final JComboBox<String> directionPicker =
            new JComboBox<>(new String[] {HIGHEST_FIRST_LABEL, LOWEST_FIRST_LABEL});
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel messageLabel = new JLabel(" ");
    /**
     * Initializes the Sort Reviews view.
     *
     * @param viewModel the Sort Reviews view model
     */

    public SortReviewsView(SortReviewsViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        final JButton sortButton = new JButton("Sort");
        sortButton.addActionListener(event -> onSortClicked());

        final JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, GAP));
        controls.add(new JLabel("Sort by:"));
        controls.add(categoryPicker);
        controls.add(directionPicker);
        controls.add(sortButton);

        final JTable table = new JTable(tableModel);

        setLayout(new BorderLayout(GAP, GAP));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);
    }

    /**
     * Sends what the user chose to the use case.
     */
    private void onSortClicked() {
        if (controller != null) {
            final SortDirection direction;
            if (HIGHEST_FIRST_LABEL.equals(directionPicker.getSelectedItem())) {
                direction = SortDirection.HIGHEST_FIRST;
            } else {
                direction = SortDirection.LOWEST_FIRST;
            }
            controller.execute(truckName, (Category) categoryPicker.getSelectedItem(), direction);
        }
    }

    /**
     * Sets the controller this view sends user actions to.
     *
     * @param controller the Sort Reviews controller
     */
    public void setController(SortReviewsController controller) {
        this.controller = controller;
    }

    /**
     * Sets the truck whose reviews are sorted.
     *
     * @param truckName the identifier of the truck
     */
    public void setTruckName(String truckName) {
        this.truckName = truckName;
    }

    @Override
    public void stateChanged() {
        final SortReviewsState state = viewModel.getState();

        tableModel.setRowCount(0);
        for (ReviewRow row : state.getReviews()) {
            tableModel.addRow(new Object[] {
                    row.getAuthor(), row.getScore(), row.getText(), row.getPosted(),
            });
        }

        if (state.getErrorMessage() != null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getErrorMessage());
        } else if (state.getReviews().isEmpty()) {
            messageLabel.setForeground(Color.BLACK);
            messageLabel.setText("No reviews yet.");
        } else {
            messageLabel.setText(" ");
        }
    }
}
