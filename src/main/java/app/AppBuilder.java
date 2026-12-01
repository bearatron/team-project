package app;

import data_access.InMemoryFoodTruckDataAccessObject;
import entities.FoodTruck;
import entities.Location;
import interface_adapter.add_menu_item.AddMenuItemController;
import interface_adapter.add_menu_item.AddMenuItemPresenter;
import interface_adapter.add_menu_item.AddMenuItemViewModel;
import java.awt.CardLayout;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import use_case.add_menu_item.AddMenuItemInputBoundary;
import use_case.add_menu_item.AddMenuItemInteractor;
import use_case.add_menu_item.AddMenuItemOutputBoundary;
import view.AddMenuItemView;
import data_access.FileTruckDataAccessObject;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.details.DetailsState;
import interface_adapter.details.DetailsViewModel;
import interface_adapter.details.DetailsViewName;
import interface_adapter.map.MapController;
import interface_adapter.map.MapPresenter;
import interface_adapter.map.MapViewModel;
import use_case.map.MapInputBoundary;
import use_case.map.MapInteractor;
import use_case.map.MapOutputBoundary;
import view.*;
import view.map.MapView;

import java.awt.*;
import javax.swing.*;

/**
 * Builds the Swing app using the builder pattern.
 *
 * <p>The top-level views (dual pane, login, signup) are cards in {@code rootPanel}, which
 * is switched by a single {@link ViewManager}. The dual pane view has the map on the left
 * and a {@link DetailsView} on the right.
 *
 * <p>Call the {@code addXView()} methods before the matching {@code addXUseCase()} methods,
 * and call {@link #build()} last.
 */
public class AppBuilder {
    static final double MAP_VIEW_SIZE = 0.6;
    // Temporary until signup/login exist: every action runs as this owner
    private static final String DEMO_OWNER = "owner";

    // DAOs
    final FileTruckDataAccessObject fileTruckDataAccessObject;
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    private final ViewManagerModel viewManagerModel;
    private final ViewManager viewManager;
    private final CardLayout rootLayout;
    private final JPanel rootPanel;
    private final InMemoryFoodTruckDataAccessObject foodTruckDataAccessObject =
            new InMemoryFoodTruckDataAccessObject();

    // dual panel: left = map, right = details
    private MapViewModel mapViewModel;
    private MapView mapView;
    private DetailsViewModel detailsViewModel;
    private DetailsView detailsView;

    // login and signup views go here when implemented
    private AddMenuItemViewModel addMenuItemViewModel;
    private AddMenuItemView addMenuItemView;

    /**
     * Creates a new AppBuilder.
     */
    public AppBuilder() {
        rootPanel = new JPanel();
        rootLayout = new CardLayout();
        rootPanel.setLayout(rootLayout);

        viewManagerModel = new ViewManagerModel();
        viewManager = new ViewManager(rootPanel, rootLayout, viewManagerModel);

        fileTruckDataAccessObject = new FileTruckDataAccessObject("locations.csv");
        cardPanel.setLayout(cardLayout);

        // Temporary sample data until trucks can be registered through signup
        foodTruckDataAccessObject.addTruck(DEMO_OWNER, new FoodTruck("Food Truck 1",
                new Location(43.66, -79.39), List.of("Korean"), List.of()));
    }

    /**
     * Adds the map view, shown in the left pane of the dual pane view.
     *
     * @return this builder
     */
    public AppBuilder addMapView() {
        mapViewModel = new MapViewModel();
        mapView = new MapView(mapViewModel, viewManagerModel);
        return this;
    }

    /**
     * Adds the details view, shown in the right pane of the dual pane view,
     * along with the cards it can switch between.
     *
     * @return this builder
     */
    public AppBuilder addDetailsView() {
        detailsViewModel = new DetailsViewModel();
        detailsView = new DetailsView(detailsViewModel);

        JPanel testView = new TestView(mapViewModel);
        detailsView.addView(testView, DetailsViewName.TEST);

        // when implemented:
        // detailsView.addView(truckOverviewView, DetailsViewName.TRUCK_OVERVIEW), etc.

        detailsViewModel.getState().setCurrentViewName(DetailsViewName.TEST);
        detailsViewModel.notifyStateChanged();
        return this;
    }

    /**
     * Adds the Add Menu Item view to the application.
     *
     * @return this builder
     */
    public AppBuilder addAddMenuItemView() {
        addMenuItemViewModel = new AddMenuItemViewModel();
        addMenuItemView = new AddMenuItemView(addMenuItemViewModel);
        addMenuItemView.setUsername(DEMO_OWNER);
        cardPanel.add(addMenuItemView, AddMenuItemViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Map Use Case, which loads the trucks shown on the map.
     * {@link #addMapView()} must be called first.
     *
     * @return this builder
     */
    public AppBuilder addMapUseCase() {
        final MapOutputBoundary presenter = new MapPresenter(mapViewModel);
        final MapInputBoundary interactor = new MapInteractor(
                fileTruckDataAccessObject,
                presenter
        );

        MapController controller = new MapController(interactor);
        mapView.setMapController(controller);
        return this;
    }

    /**
     * Adds the Add Menu Item use case to the application.
     * Must be called after {@link #addAddMenuItemView()}.
     *
     * @return this builder
     */
    public AppBuilder addAddMenuItemUseCase() {
        final AddMenuItemOutputBoundary addMenuItemPresenter =
                new AddMenuItemPresenter(addMenuItemViewModel);
        final AddMenuItemInputBoundary addMenuItemInteractor =
                new AddMenuItemInteractor(foodTruckDataAccessObject, addMenuItemPresenter);

        final AddMenuItemController addMenuItemController =
                new AddMenuItemController(addMenuItemInteractor);
        addMenuItemView.setController(addMenuItemController);
        return this;
    }

    // when implemented: addLoginView(), addSignupView()

    /**
     * Builds the main window and shows the dual pane view.
     * {@link #addMapView()} and {@link #addDetailsView()} must be called first.
     *
     * @return the application frame
     */
    public JFrame build() {
        rootPanel.add(buildDualPane(), AppViewName.DUAL_PANE.toString());
        // when implemented:
        // rootPanel.add(view, AppViewName.LOGIN.toString());
        // rootPanel.add(view, AppViewName.SIGNUP.toString());

        final JFrame application = new JFrame("UofT Food Truck Finder");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        // 16:9 aspect ratio
        application.setMinimumSize(new Dimension(960, 540));
        application.add(rootPanel);

        viewManagerModel.setState(AppViewName.DUAL_PANE);
        viewManagerModel.notifyViewChanged();

        return application;
    }

    /**
     * Lays out the map and the details panel side by side.
     * Builder helper function.
     *
     * @return the dual pane panel
     */
    private JPanel buildDualPane() {
        final GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1.0;

        JPanel dualPanePanel = new JPanel(new GridBagLayout());

        c.gridx = 0;
        c.weightx = MAP_VIEW_SIZE;
        dualPanePanel.add(mapView, c);

        c.gridx = 1;
        c.weightx = 1 - MAP_VIEW_SIZE;
        dualPanePanel.add(detailsView, c);

        // prevents auto-resizing of window based on content dimensions of each pane
        mapView.setPreferredSize(new Dimension(0, 0));
        detailsView.setPreferredSize(new Dimension(0, 0));
        return dualPanePanel;
    }
}
