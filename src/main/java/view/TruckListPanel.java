package view;

import interface_adapter.truck_list.TruckCardRow;
import interface_adapter.truck_list.TruckListState;
import interface_adapter.truck_list.TruckListViewModel;
import interface_adapter.truck_list.TruckListViewModelListener;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/**
 * The list of trucks shown in the details pane when no truck is selected.
 * Each truck is a card; clicking a card selects that truck.
 */
public class TruckListPanel extends JPanel implements TruckListViewModelListener {
    /** The text shown when there are no trucks. */
    static final String NO_TRUCKS_TEXT = "No trucks yet.";

    private static final int PADDING = 16;
    private static final int CARD_PADDING = 10;
    private static final int CARD_GAP = 8;
    private static final float TITLE_FONT_SIZE = 18f;
    private static final Color CARD_BORDER = new Color(200, 200, 200);
    private static final Color CARD_HOVER = new Color(235, 242, 255);
    private static final Color MUTED_TEXT = new Color(110, 110, 110);
    private static final String SEPARATOR = "  ·  ";

    private final TruckListViewModel viewModel;
    private final Consumer<String> onTruckClicked;

    private final VerticalStackPanel cards = new VerticalStackPanel();
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);

    /**
     * Creates the truck list and registers it as a listener on the view model.
     *
     * @param viewModel the view model holding the cards to show
     * @param onTruckClicked called with a truck's name when its card is clicked
     */
    public TruckListPanel(TruckListViewModel viewModel, Consumer<String> onTruckClicked) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);
        this.onTruckClicked = onTruckClicked;

        final JLabel title = new JLabel("Browse Food Trucks", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));

        final JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING / 2, PADDING));
        header.add(title, BorderLayout.NORTH);
        header.add(messageLabel, BorderLayout.SOUTH);

        cards.setBorder(BorderFactory.createEmptyBorder(0, PADDING, PADDING, PADDING));
        final JScrollPane scrollPane = new JScrollPane(cards);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        stateChanged();
    }

    @Override
    public void stateChanged() {
        final TruckListState state = viewModel.getState();

        cards.clearRows();
        for (TruckCardRow row : state.getCards()) {
            cards.addRow(createCard(row));
            cards.addRow(gap());
        }

        if (state.getErrorMessage() != null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(state.getErrorMessage());
            messageLabel.setVisible(true);
        } else if (state.getCards().isEmpty()) {
            messageLabel.setForeground(MUTED_TEXT);
            messageLabel.setText(NO_TRUCKS_TEXT);
            messageLabel.setVisible(true);
        } else {
            messageLabel.setVisible(false);
        }

        revalidate();
        repaint();
    }

    /**
     * Builds the clickable card for one truck.
     *
     * @param row the text to show on the card
     * @return the card
     */
    private JPanel createCard(TruckCardRow row) {
        final JLabel nameLabel = new JLabel(row.name());
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD));

        String ratingAndPrice = row.ratingText();
        if (!row.priceText().isEmpty()) {
            ratingAndPrice += SEPARATOR + row.priceText();
        }
        final JLabel ratingLabel = new JLabel(ratingAndPrice);

        final JLabel cuisineLabel = new JLabel(row.cuisineText());
        cuisineLabel.setForeground(MUTED_TEXT);

        final JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER),
                BorderFactory.createEmptyBorder(CARD_PADDING, CARD_PADDING,
                        CARD_PADDING, CARD_PADDING)));
        card.add(nameLabel);
        card.add(ratingLabel);
        if (!row.cuisineText().isEmpty()) {
            card.add(cuisineLabel);
        }
        // the labels have no listeners or tooltips of their own, so clicks reach the card
        card.setToolTipText(row.cuisineTooltip().isEmpty() ? null : row.cuisineTooltip());
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                onTruckClicked.accept(row.name());
            }

            @Override
            public void mouseEntered(MouseEvent event) {
                card.setBackground(CARD_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                card.setBackground(UIManager.getColor("Panel.background"));
            }
        });
        return card;
    }

    /**
     * Returns an empty strip that separates two cards.
     *
     * @return the gap
     */
    private static JPanel gap() {
        final JPanel gap = new JPanel();
        gap.setOpaque(false);
        gap.setPreferredSize(new Dimension(0, CARD_GAP));
        gap.setMaximumSize(new Dimension(Integer.MAX_VALUE, CARD_GAP));
        return gap;
    }
}
