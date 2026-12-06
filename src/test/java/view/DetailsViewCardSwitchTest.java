package view;

import interface_adapter.details.DetailsViewModel;
import org.junit.jupiter.api.Test;

import java.awt.Component;
import java.awt.Container;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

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
        assertEquals(2, countNavigationButtons(detailsView));
    }

    private static int countNavigationButtons(Container container) {
        int count = 0;
        for (Component component : container.getComponents()) {
            if (component instanceof JToggleButton) {
                count++;
            }
            if (component instanceof Container nested) {
                count += countNavigationButtons(nested);
            }
        }
        return count;
    }
}
