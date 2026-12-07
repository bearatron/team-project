package view;

import entities.Category;
import interface_adapter.sort_reviews.*;
import use_case.sort_reviews.SortDirection;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/**
 * The view for sorting a food truck's reviews by a rating category.
 */
public class SortReviewsView extends JPanel implements SortReviewsViewModelListener {
    private static final int PADDING = 16;
    private static final int GAP = 8;
    private static final String HIGHEST_FIRST_LABEL = "Highest first";
    private static final String LOWEST_FIRST_LABEL = "Lowest first";
    private static final String[] COLUMNS = {"Author", "Score", "Review", "Posted", "Owner Reply"};
    private static final int TEXT_COLUMN = 2;
    private static final int REPLY_COLUMN = 4;

    private final SortReviewsViewModel viewModel;
    private SortReviewsController controller;
    private String truckName = "";
    private ReplyToReviewView replyView;
    private Consumer<String> onWriteReview = name -> { };
    private List<ReviewRow> rows = new ArrayList<>();

    private final JComboBox<Category> categoryPicker = new JComboBox<>(Category.values());
    private final JComboBox<String> directionPicker =
            new JComboBox<>(new String[] {HIGHEST_FIRST_LABEL, LOWEST_FIRST_LABEL});
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel messageLabel = new JLabel(" ");
    private final JPanel bottomPanel = new JPanel();
    private final JPanel writeReviewRow = new JPanel(new FlowLayout(FlowLayout.LEFT, GAP, GAP));

    /**
     * Creates the Sort Reviews view.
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

        final JButton writeReviewButton = new JButton("Write a review");
        writeReviewButton.addActionListener(event -> onWriteReview.accept(truckName));
        writeReviewRow.add(writeReviewButton);
        writeReviewRow.setVisible(false);

        final JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.add(controls, BorderLayout.NORTH);
        toolbar.add(writeReviewRow, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(event -> onSelectionChanged());

        final WrappingRenderer wrapping = new WrappingRenderer();
        table.getColumnModel().getColumn(TEXT_COLUMN).setCellRenderer(wrapping);
        table.getColumnModel().getColumn(REPLY_COLUMN).setCellRenderer(wrapping);
        table.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                fitRowHeights();
            }
        });

        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomPanel.add(messageLabel);

        setLayout(new BorderLayout(GAP, GAP));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Sends what the user chose to the use case.
     */
    private void onSortClicked() {
        if (replyView != null) {
            replyView.clearMessage();
        }
        runSort();
    }

    /**
     * Shows the truck's reviews right away, using the default sort.
     */
    public void loadReviews() {
        runSort();
    }

    /**
     * Runs the sort with the category and direction currently picked.
     */
    private void runSort() {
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
     * Passes the selected review to the reply box.
     */
    private void onSelectionChanged() {
        if (replyView != null) {
            final int index = table.getSelectedRow();
            if (index >= 0 && index < rows.size()) {
                replyView.setSelectedReview(rows.get(index));
            } else {
                replyView.setSelectedReview(null);
            }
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
     * Sets the truck name.
     *
     * @param truckName the name of the truck
     */
    public void setTruckName(String truckName) {
        this.truckName = truckName;
    }

    /**
     * Sets the action for the Write a review button.
     *
     * @param action action for the truck whose reviews are displayed
     */
    public void setOnWriteReview(Consumer<String> action) {
        onWriteReview = action;
    }

    /**
     * Shows the review form action when a reviewer is signed in.
     *
     * @param available whether the current user can open the form
     */
    public void setWriteReviewAvailable(boolean available) {
        writeReviewRow.setVisible(available);
    }

    /**
     * Shows the reply box under the review table.
     *
     * @param replyView the Reply to Review view
     */
    public void setReplyView(ReplyToReviewView replyView) {
        this.replyView = replyView;
        replyView.setOnReplySaved(this::runSort);
        replyView.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomPanel.add(replyView);
        bottomPanel.revalidate();
    }

    @Override
    public void stateChanged() {
        final SortReviewsState state = viewModel.getState();

        rows = new ArrayList<>(state.getReviews());
        tableModel.setRowCount(0);
        for (ReviewRow row : state.getReviews()) {
            tableModel.addRow(new Object[] {
                    row.getAuthor(), row.getScore(), row.getText(), row.getPosted(),
                    row.getReplyText() == null ? "" : row.getReplyText(),
            });
        }
        fitRowHeights();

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

    /**
     * Draws a cell as wrapped text.
     */
    private static class WrappingRenderer extends JTextArea implements TableCellRenderer {
        WrappingRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            setText(value == null ? "" : value.toString());
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
            setFont(table.getFont());
            setSize(table.getColumnModel().getColumn(column).getWidth(), Short.MAX_VALUE);
            return this;
        }
    }

    /**
     * Makes every row tall enough to show its whole review and reply.
     */
    private void fitRowHeights() {
        for (int row = 0; row < table.getRowCount(); row++) {
            int height = table.getRowHeight();
            for (int column : new int[] {TEXT_COLUMN, REPLY_COLUMN}) {
                final Component cell = table.prepareRenderer(
                        table.getCellRenderer(row, column), row, column);
                height = Math.max(height, cell.getPreferredSize().height);
            }
            if (table.getRowHeight(row) != height) {
                table.setRowHeight(row, height);
            }
        }
    }
}
