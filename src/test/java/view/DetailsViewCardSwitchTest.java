package view;

import interface_adapter.details.DetailsViewModel;
import org.junit.jupiter.api.Test;

import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DetailsViewCardSwitchTest {
    @Test
    void reviewCardsCanBeSwitchedWhileOtherCardsStayOutsideNavigation() {
        final DetailsViewModel viewModel = new DetailsViewModel();
        final DetailsView detailsView = new DetailsView(viewModel);
        final JPanel reviews = new JPanel();
        final JPanel postReview = new JPanel();
        final JPanel menu = new JPanel();

        detailsView.addNavigableView(reviews, "reviews", "Reviews");
        detailsView.addNavigableView(postReview, "post review", "Write a review");
        detailsView.addView(menu, "menu");

        assertTrue(reviews.isVisible());
        detailsView.showView("post review");
        assertTrue(postReview.isVisible());
        assertFalse(reviews.isVisible());
        detailsView.showView("reviews");
        assertTrue(reviews.isVisible());
        assertFalse(postReview.isVisible());
        final JPanel toolbar = (JPanel) detailsView.getComponent(0);
        final JPanel navigation = (JPanel) toolbar.getComponent(0);
        assertEquals(2, navigation.getComponentCount());
    }
}
