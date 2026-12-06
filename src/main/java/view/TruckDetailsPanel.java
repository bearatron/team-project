package view;

import interface_adapter.truck_details.MenuRow;
import interface_adapter.truck_details.RatingRow;
import interface_adapter.truck_details.TruckDetailsState;
import interface_adapter.truck_details.TruckDetailsViewModel;
import interface_adapter.truck_details.TruckDetailsViewModelListener;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 * A truck's page, shown in the details pane when a truck is selected.
 *
 * <p>The header (name, rating, cuisines and price range) is always visible. Below it,
 * the Overview tab shows the average rating in each category, the Menu tab shows the
 * menu, and the Reviews tab is a placeholder until the reviews are added with
 * {@link #setReviewsPanel}.
 */
public class TruckDetailsPanel extends JPanel implements TruckDetailsViewModelListener {
    /** The text shown in the Menu tab when the truck has no menu items. */
    static final String NO_MENU_TEXT = "No menu items yet";

    private static final int PADDING = 16;
    private static final int ROW_GAP = 10;
    private static final int OVERVIEW_TAB = 0;
    private static final int REVIEWS_TAB = 2;
    private static final float NAME_FONT_SIZE = 20f;
    private static final float DESCRIPTION_FONT_SIZE = 11f;
    private static final Color LINK_COLOR = new Color(25, 100, 210);
    private static final Color MUTED_TEXT = new Color(110, 110, 110);
    private static final String SEPARATOR = "  ·  ";

    private final TruckDetailsViewModel viewModel;

    private final JLabel nameLabel = new JLabel(" ");
    private final JLabel ratingLabel = new JLabel(" ");
    private final JLabel infoLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");
    private final JTabbedPane tabs = new JTabbedPane();
    private final VerticalStackPanel overviewRows = new VerticalStackPanel();
    private final VerticalStackPanel menuRows = new VerticalStackPanel();

    /**
     * Creates a truck's page and registers it as a listener on the view model.
     *
     * @param viewModel the view model holding the truck's details
     * @param onBack called when the user clicks "All trucks"
     */
    public TruckDetailsPanel(TruckDetailsViewModel viewModel, Runnable onBack) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        final JButton backButton = new JButton("← All trucks");
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createEmptyBorder());
        backButton.setForeground(LINK_COLOR);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(event -> onBack.run());

        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, NAME_FONT_SIZE));
        infoLabel.setForeground(MUTED_TEXT);
        errorLabel.setForeground(Color.RED);

        final JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(PADDING / 2, PADDING, PADDING / 2, PADDING));
        header.add(backButton);
        header.add(Box.createVerticalStrut(PADDING / 2));
        header.add(nameLabel);
        header.add(ratingLabel);
        header.add(infoLabel);
        header.add(errorLabel);

        overviewRows.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        menuRows.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));

        final JLabel reviewsPlaceholder = new JLabel("Reviews coming soon.", SwingConstants.CENTER);
        reviewsPlaceholder.setForeground(MUTED_TEXT);

        tabs.addTab("Overview", scrollable(overviewRows));
        tabs.addTab("Menu", scrollable(menuRows));
        tabs.addTab("Reviews", reviewsPlaceholder);

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        stateChanged();
    }

    /**
     * Replaces the Reviews tab's placeholder, for example with the truck's reviews and
     * their summary.
     *
     * @param reviewsPanel the component to show in the Reviews tab
     */
    public void setReviewsPanel(JComponent reviewsPanel) {
        tabs.setComponentAt(REVIEWS_TAB, reviewsPanel);
    }

    @Override
    public void stateChanged() {
        final TruckDetailsState state = viewModel.getState();

        // a different truck starts on the Overview tab
        if (!state.getName().equals(nameLabel.getText())) {
            tabs.setSelectedIndex(OVERVIEW_TAB);
        }

        final boolean failed = state.getErrorMessage() != null;
        nameLabel.setText(state.getName());
        ratingLabel.setText(state.getRatingText());
        infoLabel.setText(infoText(state));
        errorLabel.setText(failed ? state.getErrorMessage() : "");
        nameLabel.setVisible(!failed);
        ratingLabel.setVisible(!failed);
        infoLabel.setVisible(!failed);
        errorLabel.setVisible(failed);
        tabs.setVisible(!failed);

        showRatings(state);
        showMenu(state);

        revalidate();
        repaint();
    }

    /**
     * Returns the cuisines and the price range as one line, leaving out whichever is empty.
     *
     * @param state the current state
     * @return the line of text
     */
    private static String infoText(TruckDetailsState state) {
        if (state.getCuisineText().isEmpty()) {
            return state.getPriceText();
        }
        if (state.getPriceText().isEmpty()) {
            return state.getCuisineText();
        }
        return state.getCuisineText() + SEPARATOR + state.getPriceText();
    }

    /**
     * Fills the Overview tab with one row per rating category.
     *
     * @param state the current state
     */
    private void showRatings(TruckDetailsState state) {
        final JPanel grid = new JPanel(new GridBagLayout());
        int row = 0;
        for (RatingRow rating : state.getRatingRows()) {
            FormRows.addFormRow(grid, row, rating.label() + ":", new JLabel(rating.valueText()));
            row++;
        }

        final JLabel title = new JLabel("Ratings");
        title.setFont(title.getFont().deriveFont(Font.BOLD));

        overviewRows.clearRows();
        overviewRows.addRow(title);
        overviewRows.addRow(grid);
    }

    /**
     * Fills the Menu tab with one row per menu item.
     *
     * @param state the current state
     */
    private void showMenu(TruckDetailsState state) {
        menuRows.clearRows();
        if (state.getMenuRows().isEmpty()) {
            final JLabel empty = new JLabel(NO_MENU_TEXT);
            empty.setForeground(MUTED_TEXT);
            menuRows.addRow(empty);
            return;
        }
        for (MenuRow item : state.getMenuRows()) {
            menuRows.addRow(createMenuRow(item));
        }
    }

    /**
     * Builds the row for one menu item: the name and price on top, and the description
     * underneath in smaller grey text.
     *
     * @param item the menu item
     * @return the row
     */
    private static JPanel createMenuRow(MenuRow item) {
        final JLabel name = new JLabel(item.name());
        name.setFont(name.getFont().deriveFont(Font.BOLD));

        final JPanel top = new JPanel(new BorderLayout());
        top.add(name, BorderLayout.CENTER);
        top.add(new JLabel(item.priceText()), BorderLayout.EAST);

        final JPanel row = new JPanel(new BorderLayout());
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, ROW_GAP, 0));
        row.add(top, BorderLayout.NORTH);

        if (!item.description().isEmpty()) {
            final JTextArea description = new JTextArea(item.description());
            description.setLineWrap(true);
            description.setWrapStyleWord(true);
            description.setEditable(false);
            description.setFocusable(false);
            description.setOpaque(false);
            description.setBorder(BorderFactory.createEmptyBorder());
            description.setFont(name.getFont().deriveFont(Font.PLAIN, DESCRIPTION_FONT_SIZE));
            description.setForeground(MUTED_TEXT);
            row.add(description, BorderLayout.CENTER);
        }
        return row;
    }

    /**
     * Wraps a tab's contents in a scroll pane without a border.
     *
     * @param content the tab's contents
     * @return the scroll pane
     */
    private static JScrollPane scrollable(JComponent content) {
        final JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        return scrollPane;
    }
}
