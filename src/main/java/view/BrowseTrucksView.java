package view;

import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.details.DetailsViewModel;
import interface_adapter.list_trucks.ListTrucksController;
import interface_adapter.map.MapState;
import interface_adapter.map.MapViewModel;
import interface_adapter.map.MapViewModelListener;
import interface_adapter.truck_details.TruckDetailsViewModel;
import interface_adapter.truck_list.TruckListViewModel;
import interface_adapter.view_truck_details.ViewTruckDetailsController;

import java.awt.CardLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * The details pane's default screen for browsing trucks.
 *
 * <p>It shows the truck list when no truck is selected, and the selected truck's page
 * otherwise. The selection lives in the {@link MapViewModel}, so the map and this view
 * always agree: clicking a pin or a card selects a truck, and clicking empty map space or
 * "All trucks" clears the selection. This view never draws the pins itself.
 */
public class BrowseTrucksView extends JPanel {
    /** The name this view is registered under in the details pane. */
    public static final String VIEW_NAME = "browse trucks";

    private static final String LIST_CARD = "list";
    private static final String DETAILS_CARD = "details";

    private final MapViewModel mapViewModel;
    private final ViewManagerModel viewManagerModel;
    private final DetailsViewModel detailsViewModel;
    private final TruckDetailsPanel truckDetailsPanel;
    private final CardLayout cardLayout = new CardLayout();

    private ListTrucksController listTrucksController;
    private ViewTruckDetailsController viewTruckDetailsController;

    /**
     * Creates the browse view and registers it as a listener on the given models.
     *
     * @param mapViewModel the map's view model, which holds the selected truck
     * @param viewManagerModel the top-level view model; the list reloads whenever the
     *     dual pane is shown
     * @param detailsViewModel the details pane's view model; the selected truck's page
     *     reloads whenever this view is shown again
     * @param truckListViewModel the truck list's view model
     * @param truckDetailsViewModel the truck page's view model
     */
    public BrowseTrucksView(MapViewModel mapViewModel, ViewManagerModel viewManagerModel,
                            DetailsViewModel detailsViewModel,
                            TruckListViewModel truckListViewModel,
                            TruckDetailsViewModel truckDetailsViewModel) {
        this.mapViewModel = mapViewModel;
        this.viewManagerModel = viewManagerModel;
        this.detailsViewModel = detailsViewModel;

        final TruckListPanel truckListPanel = new TruckListPanel(truckListViewModel, this::selectTruck);
        truckDetailsPanel = new TruckDetailsPanel(truckDetailsViewModel, () -> selectTruck(null));

        setLayout(cardLayout);
        add(truckListPanel, LIST_CARD);
        add(truckDetailsPanel, DETAILS_CARD);

        mapViewModel.addListener(new MapViewModelListener() {
            @Override
            public void stateChanged() {
                // the pins changed; the list is loaded separately by the List Trucks use case
            }

            @Override
            public void selectionChanged() {
                showSelection();
            }
        });
        viewManagerModel.addListener(this::onAppViewChanged);
        detailsViewModel.addListener(this::onDetailsViewChanged);
    }

    /**
     * Sets the controller used to load the truck list.
     *
     * @param listTrucksController the List Trucks controller
     */
    public void setListTrucksController(ListTrucksController listTrucksController) {
        this.listTrucksController = listTrucksController;
    }

    /**
     * Sets the controller used to load a truck's page.
     *
     * @param viewTruckDetailsController the View Truck Details controller
     */
    public void setViewTruckDetailsController(ViewTruckDetailsController viewTruckDetailsController) {
        this.viewTruckDetailsController = viewTruckDetailsController;
    }

    /**
     * Replaces the Reviews tab's placeholder on a truck's page.
     *
     * @param reviewsPanel the component to show in the Reviews tab
     */
    public void setReviewsPanel(JComponent reviewsPanel) {
        truckDetailsPanel.setReviewsPanel(reviewsPanel);
    }

    /**
     * Loads the truck list.
     */
    public void loadTrucks() {
        if (listTrucksController != null) {
            listTrucksController.execute();
        }
    }

    /**
     * Reloads the truck list and the selected truck's page, so their ratings and
     * review counts are up to date, for example after a review was posted. Stays on
     * the current tab of the truck's page.
     */
    public void refreshTrucks() {
        loadTrucks();
        final String selected = mapViewModel.getState().getSelectedTruckName();
        if (selected != null && viewTruckDetailsController != null) {
            viewTruckDetailsController.execute(selected);
        }
    }

    /**
     * Selects a truck, exactly like clicking its pin on the map.
     *
     * @param truckName the truck to select, or null to clear the selection
     */
    private void selectTruck(String truckName) {
        final MapState state = mapViewModel.getState();
        state.setSelectedTruckName(truckName);
        mapViewModel.notifySelectionChanged();
    }

    /**
     * Shows the truck list if no truck is selected, or loads and shows the selected
     * truck's page.
     */
    private void showSelection() {
        final String selected = mapViewModel.getState().getSelectedTruckName();
        if (selected == null) {
            cardLayout.show(this, LIST_CARD);
        } else {
            if (viewTruckDetailsController != null) {
                viewTruckDetailsController.execute(selected);
            }
            cardLayout.show(this, DETAILS_CARD);
        }
    }

    /**
     * Reloads the truck list whenever the dual pane is shown, at the same time as the map.
     */
    private void onAppViewChanged() {
        if (viewManagerModel.getCurrentViewName() == AppViewName.DUAL_PANE) {
            loadTrucks();
        }
    }

    /**
     * Reloads this view whenever the details pane switches back to it, so an owner who
     * just edited their truck sees the change.
     */
    private void onDetailsViewChanged() {
        if (VIEW_NAME.equals(detailsViewModel.getState().getCurrentViewName())) {
            loadTrucks();
            showSelection();
        }
    }
}
