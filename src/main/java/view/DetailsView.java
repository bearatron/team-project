package view;

import interface_adapter.details.DetailsViewModel;
import interface_adapter.details.DetailsViewModelListener;

import java.awt.*;
import javax.swing.*;

/**
 * The right-hand details panel of the dual pane view.
 *
 * <p>It holds one card per view added with {@link #addView} and shows the
 * card whose name matches the current view name in the state of its
 * {@link DetailsViewModel}.
 */
public class DetailsView extends JPanel implements DetailsViewModelListener {
    private final BorderLayout borderLayout;
    private final CardLayout cardLayout;
    private final JPanel cardPanel;
    private final DetailsViewModel detailsViewModel;
    private TopBarView topBarView;

    /**
     * Creates the details panel and registers it as a listener on the view model.
     *
     * @param detailsViewModel the view model that decides which card is shown
     */
    public DetailsView(DetailsViewModel detailsViewModel) {
        this.detailsViewModel = detailsViewModel;
        this.detailsViewModel.addListener(this);

        this.borderLayout = new BorderLayout();
        setLayout(borderLayout);

        this.cardPanel = new JPanel();
        this.cardLayout = new CardLayout();
        cardPanel.setLayout(cardLayout);
        add(cardPanel, BorderLayout.CENTER);
    }

    /**
     * Adds the top bar above the cards in this panel.
     *
     * @param topBarView the top bar to show at the top of this panel
     */
    public void addTopBarView(TopBarView topBarView) {
        this.topBarView = topBarView;
        add(topBarView, BorderLayout.NORTH);
    }

    /**
     * Adds a card to this panel.
     *
     * @param view the view to add
     * @param name the name used to switch to it
     */
    public void addView(JPanel view, String name) {
        cardPanel.add(view, name);
    }

    @Override
    public void stateChanged() {
        cardLayout.show(cardPanel, detailsViewModel.getState().getCurrentViewName());
    }

}
