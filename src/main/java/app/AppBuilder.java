package app;

import data_access.DataBase;
import data_access.FileTruckDataAccessObject;
import data_access.InMemoryCurrentUserDataAccessObject;
import data_access.InMemoryFoodTruckDataAccessObject;
import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import entities.User;
import entities.UserType;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_menu_item.*;
import interface_adapter.cuisine_form.CuisineFormViewModel;
import interface_adapter.details.*;
import interface_adapter.edit_cuisine.EditCuisineController;
import interface_adapter.edit_cuisine.EditCuisinePresenter;
import interface_adapter.edit_menu_item.*;
import interface_adapter.manage_menu.ManageMenuViewModel;
import interface_adapter.map.*;
import interface_adapter.remove_menu_item.*;
import interface_adapter.test.TestViewModel;
import interface_adapter.top_bar.TopBarState;
import interface_adapter.top_bar.TopBarViewModel;
import interface_adapter.view_owner_cuisine.ViewOwnerCuisineController;
import interface_adapter.view_owner_cuisine.ViewOwnerCuisinePresenter;
import interface_adapter.view_owner_menu.*;
import use_case.add_menu_item.*;
import use_case.edit_cuisine.EditCuisineInputBoundary;
import use_case.edit_cuisine.EditCuisineInteractor;
import use_case.edit_cuisine.EditCuisineOutputBoundary;
import use_case.edit_menu_item.*;
import use_case.map.*;
import use_case.remove_menu_item.*;
import use_case.view_owner_cuisine.ViewOwnerCuisineInputBoundary;
import use_case.view_owner_cuisine.ViewOwnerCuisineInteractor;
import use_case.view_owner_cuisine.ViewOwnerCuisineOutputBoundary;
import use_case.view_owner_menu.*;
import view.*;
import view.map.MapView;

import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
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
    static final double MAP_VIEW_SIZE = 0.5;
    // Temporary until signup/login exist: every action runs as this owner
    private static final String DEMO_OWNER = "owner";

    // DAOs
    private final DataBase database;
    private final InMemoryCurrentUserDataAccessObject currentUserDataAccessObject;
    final FileTruckDataAccessObject fileTruckDataAccessObject;
    private final InMemoryFoodTruckDataAccessObject foodTruckDataAccessObject =
            new InMemoryFoodTruckDataAccessObject();

    // Root view for app
    private final ViewManagerModel viewManagerModel;
    private final ViewManager viewManager;
    private final CardLayout rootLayout;
    private final JPanel rootPanel;

    // dual panel: left = map, right = details
    private MapViewModel mapViewModel;
    private MapView mapView;
    private DetailsViewModel detailsViewModel;
    private DetailsView detailsView;

    private TopBarViewModel topBarViewModel;
    private TopBarView topBarView;

    private TestViewModel testViewModel;
    private TestView testView;

    private AddMenuItemViewModel addMenuItemViewModel;
    private AddMenuItemView addMenuItemView;

    private RemoveMenuItemViewModel removeMenuItemViewModel;
    private RemoveMenuItemView removeMenuItemView;

    private ManageMenuViewModel manageMenuViewModel;
    private ManageMenuView manageMenuView;

    private CuisineFormViewModel cuisineFormViewModel;
    private CuisineFormView cuisineFormView;
    private EditTruckView editTruckView;

    /**
     * Creates a new AppBuilder.
     */
    public AppBuilder() {
        rootPanel = new JPanel();
        rootLayout = new CardLayout();
        rootPanel.setLayout(rootLayout);

        viewManagerModel = new ViewManagerModel();
        viewManager = new ViewManager(rootPanel, rootLayout, viewManagerModel);

        database = new DataBase("./database/app_database.db");
        database.initialize();
        currentUserDataAccessObject = new InMemoryCurrentUserDataAccessObject();
        fileTruckDataAccessObject = new FileTruckDataAccessObject("locations.csv");

        // Temporary sample data until trucks can be registered through signup
        final FoodTruck demoTruck = new FoodTruck("Food Truck 1",
                new Location(43.66, -79.39), List.of("Korean"), List.of());
        demoTruck.addMenuItem(new MenuItem("Bibimbap", "Rice bowl with vegetables and egg",
                new BigDecimal("12.00")));
        demoTruck.addMenuItem(new MenuItem("Tteokbokki", "Spicy rice cakes",
                new BigDecimal("8.50")));
        foodTruckDataAccessObject.addTruck(DEMO_OWNER, demoTruck);
    }

    /**
     * Temporary: checks that the database was initialized.
     * Remove before submitting.
     *
     * @return this builder
     */
    public AppBuilder testDatabase() {
        database.newUser(new User("test_user", UserType.REVIEWER), "pw");
        System.out.println("Loaded from DB: " + database.loadUser("test_user").getUserName());
        return this;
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

        detailsViewModel.getState().setCurrentViewName("");
        detailsViewModel.notifyStateChanged();
        return this;
    }

    /**
     * Creates the top bar and its view model and adds the bar to the top of the details panel.
     * Call this after the details panel has been created.
     *
     * @return this builder
     */
    public AppBuilder addTopBarView() {
        topBarViewModel = new TopBarViewModel();
        topBarView = new TopBarView(topBarViewModel);
        detailsView.addTopBarView(topBarView);

        // temporary action methods
        // TODO: replace with the login, signup and logout use cases
        topBarView.setLoginAction(() -> {
            topBarViewModel.getState().setUser("bob", UserType.OWNER);
            topBarViewModel.notifyUserChanged();
        });
        topBarView.setSignupAction(() -> {
            topBarViewModel.getState().setUser("alice", UserType.REVIEWER);
            topBarViewModel.notifyUserChanged();
        });
        topBarView.setLogoutAction(() -> {
            topBarViewModel.getState().resetUser();
            topBarViewModel.notifyUserChanged();
        });

        return this;
    }

    /**
     * Adds a test view to the details panel.
     *
     * @return this builder
     */
    public AppBuilder addTestView() {
        testViewModel = new TestViewModel();
        testView = new TestView(testViewModel, mapViewModel);
        detailsView.addView(testView, TestViewModel.VIEW_NAME);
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
        detailsView.addView(addMenuItemView, AddMenuItemViewModel.VIEW_NAME);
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

    /**
     * Adds the Remove Menu Item view to the application.
     *
     * @return this builder
     */
    public AppBuilder addRemoveMenuItemView() {
        removeMenuItemViewModel = new RemoveMenuItemViewModel();
        removeMenuItemView = new RemoveMenuItemView(removeMenuItemViewModel);
        removeMenuItemView.setUsername(DEMO_OWNER);
        detailsView.addView(removeMenuItemView, RemoveMenuItemViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Remove Menu Item use case to the application.
     * Must be called after {@link #addRemoveMenuItemView()}.
     *
     * @return this builder
     */
    public AppBuilder addRemoveMenuItemUseCase() {
        final RemoveMenuItemOutputBoundary removeMenuItemPresenter =
                new RemoveMenuItemPresenter(removeMenuItemViewModel);
        final RemoveMenuItemInputBoundary removeMenuItemInteractor =
                new RemoveMenuItemInteractor(foodTruckDataAccessObject, removeMenuItemPresenter);

        final RemoveMenuItemController removeMenuItemController =
                new RemoveMenuItemController(removeMenuItemInteractor);
        removeMenuItemView.setController(removeMenuItemController);
        return this;
    }

    /**
     * Adds the Manage Menu view to the application. It is shown as the Edit
     * Menu section of the Edit my truck screen, added by {@link #addEditTruckView()}.
     *
     * @return this builder
     */
    public AppBuilder addManageMenuView() {
        manageMenuViewModel = new ManageMenuViewModel();
        manageMenuView = new ManageMenuView(manageMenuViewModel);
        manageMenuView.setUsername(DEMO_OWNER);
        return this;
    }

    /**
     * Adds the View Owner Menu and Edit Menu Item use cases to the application,
     * then loads the owner's menu into the Manage Menu view.
     * Must be called after {@link #addManageMenuView()}.
     *
     * @return this builder
     */
    public AppBuilder addManageMenuUseCases() {
        final ViewOwnerMenuOutputBoundary viewOwnerMenuPresenter =
                new ViewOwnerMenuPresenter(manageMenuViewModel);
        final ViewOwnerMenuInputBoundary viewOwnerMenuInteractor =
                new ViewOwnerMenuInteractor(foodTruckDataAccessObject, viewOwnerMenuPresenter);
        manageMenuView.setViewOwnerMenuController(
                new ViewOwnerMenuController(viewOwnerMenuInteractor));

        final EditMenuItemOutputBoundary editMenuItemPresenter =
                new EditMenuItemPresenter(manageMenuViewModel);
        final EditMenuItemInputBoundary editMenuItemInteractor =
                new EditMenuItemInteractor(foodTruckDataAccessObject, editMenuItemPresenter);
        manageMenuView.setEditController(new EditMenuItemController(editMenuItemInteractor));

        manageMenuView.loadMenu();
        return this;
    }

    /**
     * Adds the owner's Edit my truck screen to the details pane: the Edit
     * Details section on top and the Manage Menu view below it.
     * Must be called after {@link #addManageMenuView()}.
     *
     * @return this builder
     */
    public AppBuilder addEditTruckView() {
        cuisineFormViewModel = new CuisineFormViewModel();
        cuisineFormView = new CuisineFormView(cuisineFormViewModel);
        cuisineFormView.setUsername(DEMO_OWNER);

        editTruckView = new EditTruckView(cuisineFormView, manageMenuView, manageMenuViewModel);
        detailsView.addView(editTruckView, EditTruckView.VIEW_NAME);

        // Temporary until there is navigation: show this screen in the details pane
        detailsViewModel.getState().setCurrentViewName(EditTruckView.VIEW_NAME);
        detailsViewModel.notifyStateChanged();
        return this;
    }

    /**
     * Adds the View Owner Cuisine and Edit Cuisine use cases to the application,
     * then loads the owner's truck into the Edit my truck screen.
     * Must be called after {@link #addEditTruckView()} and {@link #addManageMenuUseCases()}.
     *
     * @return this builder
     */
    public AppBuilder addCuisineUseCases() {
        final ViewOwnerCuisineOutputBoundary viewOwnerCuisinePresenter =
                new ViewOwnerCuisinePresenter(cuisineFormViewModel);
        final ViewOwnerCuisineInputBoundary viewOwnerCuisineInteractor =
                new ViewOwnerCuisineInteractor(
                        foodTruckDataAccessObject, viewOwnerCuisinePresenter);
        cuisineFormView.setViewOwnerCuisineController(
                new ViewOwnerCuisineController(viewOwnerCuisineInteractor));

        final EditCuisineOutputBoundary editCuisinePresenter =
                new EditCuisinePresenter(cuisineFormViewModel);
        final EditCuisineInputBoundary editCuisineInteractor =
                new EditCuisineInteractor(foodTruckDataAccessObject, editCuisinePresenter);
        cuisineFormView.setEditCuisineController(new EditCuisineController(editCuisineInteractor));

        editTruckView.loadTruck();
        return this;
    }

    /**
     * Builds the main window and shows the dual pane view.
     * {@link #addMapView()} and {@link #addDetailsView()} must be called first.
     *
     * @return the application frame
     */
    public JFrame build() {
        rootPanel.add(buildDualPane(), AppViewName.DUAL_PANE.toString());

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
