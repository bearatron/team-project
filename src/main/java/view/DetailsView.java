package view;

import interface_adapter.details.DetailsViewModel;
import interface_adapter.details.DetailsViewModelListener;
import view.components.PillToggleButton;
import view.components.RefreshableCard;
import view.components.SegmentedNavigationPanel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

/** The right-hand detail panel that switches between registered view cards. */
public class DetailsView extends JPanel implements DetailsViewModelListener {
    private final CardLayout cardLayout;
    private final JPanel cardsPanel;
    private final JPanel toolbar;
    private final SegmentedNavigationPanel navigationPanel;
    private final ButtonGroup navigationGroup = new ButtonGroup();
    private final Map<String, JToggleButton> navigationButtons = new LinkedHashMap<>();
    private final Map<String, JPanel> cardViews = new LinkedHashMap<>();
    private final DetailsViewModel detailsViewModel;

    /**
     * Creates the details panel and registers it as a view-model listener.
     *
     * @param detailsViewModel model that selects the visible card
     */
    public DetailsView(DetailsViewModel detailsViewModel) {
        this.cardLayout = new CardLayout();
        this.cardsPanel = new JPanel(cardLayout);
        this.navigationPanel = new SegmentedNavigationPanel();
        this.detailsViewModel = detailsViewModel;
        detailsViewModel.addListener(this);
        setLayout(new BorderLayout());
        this.toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(232, 235, 240)),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        navigationPanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        toolbar.add(navigationPanel, BorderLayout.CENTER);
        add(toolbar, BorderLayout.NORTH);
        add(cardsPanel, BorderLayout.CENTER);
    }

    /** Adds the account bar above the segmented card navigation. */
    public void addTopBarView(TopBarView topBarView) {
        toolbar.add(topBarView, BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    /**
     * Adds a card without exposing it in review navigation.
     *
     * @param view card to add
     * @param name card name used by {@link #showView(String)}
     */
    public void addView(JPanel view, String name) {
        cardsPanel.add(view, name);
        cardViews.put(name, view);
    }

    /**
     * Adds a card and a toggle for switching to it.
     *
     * @param view card to add
     * @param name card name used by the details view model
     * @param label text shown in the navigation toggle
     */
    public void addNavigableView(JPanel view, String name, String label) {
        addView(view, name);
        final JToggleButton button = new PillToggleButton(label);
        button.setForeground(new Color(95, 102, 112));
        button.addActionListener(event -> showView(name));
        navigationGroup.add(button);
        navigationButtons.put(name, button);
        navigationPanel.add(button);
        if (detailsViewModel.getState().getCurrentViewName() == null
                || detailsViewModel.getState().getCurrentViewName().isEmpty()) {
            showView(name);
        }
    }

    /**
     * Selects a registered card and updates the view-model state.
     *
     * @param name registered card name
     */
    public void showView(String name) {
        detailsViewModel.getState().setCurrentViewName(name);
        detailsViewModel.notifyStateChanged();
        final JToggleButton button = navigationButtons.get(name);
        if (button != null) {
            button.setSelected(true);
        } else {
            navigationGroup.clearSelection();
        }
    }

    @Override
    public void stateChanged() {
        final String name = detailsViewModel.getState().getCurrentViewName();
        if (name != null && !name.isEmpty()) {
            cardLayout.show(cardsPanel, name);
            final JToggleButton button = navigationButtons.get(name);
            if (button != null) {
                button.setSelected(true);
            } else {
                navigationGroup.clearSelection();
            }
            final JPanel card = cardViews.get(name);
            if (card instanceof RefreshableCard refreshableCard) {
                refreshableCard.onShown();
            }
        }
    }

}
