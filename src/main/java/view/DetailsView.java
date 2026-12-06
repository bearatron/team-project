package view;

import interface_adapter.details.DetailsViewModel;
import interface_adapter.details.DetailsViewModelListener;
import view.components.RefreshableCard;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

/** The right-hand panel for switching between truck details and review cards. */
public class DetailsView extends JPanel implements DetailsViewModelListener {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final JPanel headerPanel = new JPanel(new BorderLayout());
    private final JPanel navigationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private final ButtonGroup navigationGroup = new ButtonGroup();
    private final Map<String, JToggleButton> navigationButtons = new LinkedHashMap<>();
    private final Map<String, JPanel> cardViews = new LinkedHashMap<>();
    private final DetailsViewModel detailsViewModel;

    /** Creates the details panel and registers it as a view-model listener. */
    public DetailsView(DetailsViewModel detailsViewModel) {
        this.detailsViewModel = detailsViewModel;
        detailsViewModel.addListener(this);
        setLayout(new BorderLayout());
        headerPanel.add(navigationPanel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);
    }

    /** Adds the account bar above the card navigation. */
    public void addTopBarView(TopBarView topBarView) {
        headerPanel.add(topBarView, BorderLayout.NORTH);
    }

    /** Adds a card that can be selected programmatically. */
    public void addView(JPanel view, String name) {
        cardPanel.add(view, name);
        cardViews.put(name, view);
    }

    /** Adds a card and a matching toggle to the details navigation. */
    public void addNavigableView(JPanel view, String name, String label) {
        addView(view, name);
        final JToggleButton button = new JToggleButton(label);
        button.addActionListener(event -> showView(name));
        navigationGroup.add(button);
        navigationButtons.put(name, button);
        navigationPanel.add(button);
        if (detailsViewModel.getState().getCurrentViewName() == null
                || detailsViewModel.getState().getCurrentViewName().isEmpty()) {
            showView(name);
        }
    }

    /** Selects a card and updates the shared details view state. */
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
        if (name == null || name.isEmpty()) {
            return;
        }
        cardLayout.show(cardPanel, name);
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
