package view;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.details.DetailsViewModel;
import org.junit.jupiter.api.Test;

import javax.swing.JPanel;
import javax.swing.JToggleButton;

class DetailsViewCardSwitchTest {
    @Test
    void addedCardsCanBeSelectedFromTheDetailsNavigation() {
        final DetailsViewModel viewModel = new DetailsViewModel();
        final DetailsView detailsView = new DetailsView(viewModel);
        final JPanel truckDetails = new JPanel();
        final JPanel postReview = new JPanel();
        detailsView.addView(truckDetails, "Truck details");
        detailsView.addView(postReview, "Post review");
        viewModel.notifyStateChanged();

        assertTrue(truckDetails.isVisible());
        final JPanel toolbar = (JPanel) detailsView.getComponent(0);
        final JPanel navigation = (JPanel) toolbar.getComponent(0);
        ((JToggleButton) navigation.getComponent(1)).doClick();

        assertFalse(truckDetails.isVisible());
        assertTrue(postReview.isVisible());
    }
}
