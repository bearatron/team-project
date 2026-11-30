package view;

import interface_adapter.details.DetailsViewModel;
import interface_adapter.details.DetailsViewModelListener;
import interface_adapter.details.DetailsViewName;

import java.awt.*;
import javax.swing.*;

/**
 * The right-hand details panel of the dual pane view.
 *
 * <p>It holds one card per {@link DetailsViewName} and shows the card named by the
 * current state of its {@link DetailsViewModel}.
 */
public class DetailsView extends JPanel implements DetailsViewModelListener {
    private final CardLayout cardLayout;
    private final DetailsViewModel detailsViewModel;

    /**
     * Creates the details panel and registers it as a listener on the view model.
     *
     * @param detailsViewModel the view model that decides which card is shown
     */
    public DetailsView(DetailsViewModel detailsViewModel) {
        this.cardLayout = new CardLayout();
        this.detailsViewModel = detailsViewModel;
        this.detailsViewModel.addListener(this);
        setLayout(cardLayout);
    }

    /**
     * Adds a card to this panel.
     *
     * @param view the view to add
     * @param name the name used to switch to it
     */
    public void addView(JPanel view, DetailsViewName name) {
        add(view, name.toString());
    }

    @Override
    public void stateChanged() {
        cardLayout.show(this, detailsViewModel.getState().getCurrentViewName().toString());
    }

}
