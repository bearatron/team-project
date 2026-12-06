package app;

import data_access.*;
import data_access.*;
import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import entities.User;
import entities.UserType;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_menu_item.*;
import interface_adapter.cuisine_form.*;
import interface_adapter.details.*;
import interface_adapter.edit_cuisine.*;
import interface_adapter.edit_menu_item.*;
import interface_adapter.edit_truck_location.*;
import interface_adapter.list_trucks.*;
import interface_adapter.location_form.LocationFormViewModel;
import interface_adapter.manage_menu.ManageMenuViewModel;
import interface_adapter.map.*;
import interface_adapter.remove_menu_item.*;
import interface_adapter.test.TestViewModel;
import interface_adapter.top_bar.TopBarViewModel;
import interface_adapter.truck_details.TruckDetailsViewModel;
import interface_adapter.truck_list.TruckListViewModel;
import interface_adapter.view_owner_cuisine.*;
import interface_adapter.view_owner_location.*;
import interface_adapter.view_owner_menu.*;
import interface_adapter.view_truck_details.*;
import use_case.add_menu_item.*;
import use_case.edit_cuisine.*;
import use_case.edit_menu_item.*;
import use_case.edit_truck_location.*;
import use_case.list_trucks.*;
import use_case.map.*;
import use_case.remove_menu_item.*;
import use_case.view_owner_cuisine.*;
import use_case.view_owner_location.*;
import use_case.view_owner_menu.*;
import use_case.view_truck_details.*;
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
    private final DatabaseMapDataAccessObject databaseMapDataAccessObject;
    private final DatabaseOwnerTruckDataAccessObject ownerTruckDataAccessObject;
    private final DatabaseBrowseTrucksDataAccessObject browseTrucksDataAccessObject;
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

    private ManageMenuViewModel manageMenuViewModel;
    private ManageMenuView manageMenuView;

    private CuisineFormViewModel cuisineFormViewModel;
    private CuisineFormView cuisineFormView;
    private EditTruckView editTruckView;

    private LocationFormViewModel locationFormViewModel;
    private LocationFormView locationFormView;

    private TruckListViewModel truckListViewModel;
    private TruckDetailsViewModel truckDetailsViewModel;
    private BrowseTrucksView browseTrucksView;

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

        DatabaseSeeder seeder = new DatabaseSeeder(database, database,
                DatabaseSeeder.SeedFiles.inDirectory("/seed_data/"));
        // seeder.clearFoodTrucks();
        seeder.seed();

        currentUserDataAccessObject = new InMemoryCurrentUserDataAccessObject();
        databaseMapDataAccessObject = new DatabaseMapDataAccessObject(database);

        // Temporary sample data until trucks can be registered through signup
        final FoodTruck demoTruck = new FoodTruck("Food Truck 1",
                new Location(43.66, -79.39), List.of("Korean"), List.of());
        demoTruck.addMenuItem(new MenuItem("Bibimbap", "Rice bowl with vegetables and egg",
                new BigDecimal("12.00")));
        demoTruck.addMenuItem(new MenuItem("Tteokbokki", "Spicy rice cakes",
                new BigDecimal("8.50")));
        foodTruckDataAccessObject.addTruck(DEMO_OWNER, demoTruck);

        // Temporary: also store the demo owner and truck in the database, so the
        // truck shows on the map and its location can be updated
        final User demoOwner = new User(DEMO_OWNER, UserType.OWNER);
        database.newUser(demoOwner, "password");

        if (database.getTruckByOwner(demoOwner) == null) {
            database.saveFoodTruck(demoTruck, demoOwner);
        }

        ownerTruckDataAccessObject = new DatabaseOwnerTruckDataAccessObject(database, database);
        browseTrucksDataAccessObject = new DatabaseBrowseTrucksDataAccessObject(database);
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
     * Adds the Map Use Case, which loads the trucks shown on the map.
     * {@link #addMapView()} must be called first.
     *
     * @return this builder
     */
    public AppBuilder addMapUseCase() {
        final MapOutputBoundary presenter = new MapPresenter(mapViewModel);
        final MapInputBoundary interactor = new MapInteractor(
                databaseMapDataAccessObject,
                presenter
        );

        MapController controller = new MapController(interactor);
        mapView.setMapController(controller);
        return this;
    }

    /**
     * Adds the Manage Menu view to the application. It is shown as the Edit
     * Menu section of the Edit my truck screen, added by {@link #addEditTruckView()}.
     * Its Add item button opens the Add Menu Item view in a popup.
     *
     * @return this builder
     */
    public AppBuilder addManageMenuView() {
        manageMenuViewModel = new ManageMenuViewModel();
        manageMenuView = new ManageMenuView(manageMenuViewModel);
        manageMenuView.setUsername(DEMO_OWNER);

        addMenuItemViewModel = new AddMenuItemViewModel();
        addMenuItemView = new AddMenuItemView(addMenuItemViewModel);
        addMenuItemView.setUsername(DEMO_OWNER);
        manageMenuView.setAddMenuItemView(addMenuItemView);
        return this;
    }

    /**
     * Adds the View Owner Menu, Add Menu Item, Edit Menu Item and Remove Menu
     * Item use cases to the application, then loads the owner's menu into the
     * Manage Menu view.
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

        final AddMenuItemOutputBoundary addMenuItemPresenter =
                new AddMenuItemPresenter(addMenuItemViewModel);
        final AddMenuItemInputBoundary addMenuItemInteractor =
                new AddMenuItemInteractor(foodTruckDataAccessObject, addMenuItemPresenter);
        addMenuItemView.setController(new AddMenuItemController(addMenuItemInteractor));

        final EditMenuItemOutputBoundary editMenuItemPresenter =
                new EditMenuItemPresenter(manageMenuViewModel);
        final EditMenuItemInputBoundary editMenuItemInteractor =
                new EditMenuItemInteractor(foodTruckDataAccessObject, editMenuItemPresenter);
        manageMenuView.setEditController(new EditMenuItemController(editMenuItemInteractor));

        final RemoveMenuItemOutputBoundary removeMenuItemPresenter =
                new RemoveMenuItemPresenter(manageMenuViewModel);
        final RemoveMenuItemInputBoundary removeMenuItemInteractor =
                new RemoveMenuItemInteractor(foodTruckDataAccessObject, removeMenuItemPresenter);
        manageMenuView.setRemoveController(new RemoveMenuItemController(removeMenuItemInteractor));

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

        locationFormViewModel = new LocationFormViewModel();
        locationFormView = new LocationFormView(locationFormViewModel);
        locationFormView.setUsername(DEMO_OWNER);
        mapView.setLocationFormViewModel(locationFormViewModel);

        editTruckView = new EditTruckView(cuisineFormView, locationFormView,
                manageMenuView, manageMenuViewModel);
        detailsView.addView(editTruckView, EditTruckView.VIEW_NAME);

        // Not shown at startup: the browse screen is the default. Until the top bar's
        // Edit my truck button is wired up (edit-truck-navigation), nothing opens this screen.
        // detailsViewModel.getState().setCurrentViewName(EditTruckView.VIEW_NAME);
        // detailsViewModel.notifyStateChanged();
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
     * Adds the View Owner Location and Edit Truck Location use cases to the
     * application, then loads the owner's location, which selects their truck
     * on the map and lets them move it.
     * Must be called after {@link #addMapView()} and {@link #addEditTruckView()}.
     *
     * @return this builder
     */
    public AppBuilder addLocationUseCases() {
        final ViewOwnerLocationOutputBoundary viewOwnerLocationPresenter =
                new ViewOwnerLocationPresenter(locationFormViewModel, mapViewModel);
        final ViewOwnerLocationInputBoundary viewOwnerLocationInteractor =
                new ViewOwnerLocationInteractor(
                        ownerTruckDataAccessObject, viewOwnerLocationPresenter);
        locationFormView.setViewOwnerLocationController(
                new ViewOwnerLocationController(viewOwnerLocationInteractor));

        final EditTruckLocationOutputBoundary editTruckLocationPresenter =
                new EditTruckLocationPresenter(locationFormViewModel, mapViewModel);
        final EditTruckLocationInputBoundary editTruckLocationInteractor =
                new EditTruckLocationInteractor(
                        ownerTruckDataAccessObject, editTruckLocationPresenter);
        locationFormView.setEditTruckLocationController(
                new EditTruckLocationController(editTruckLocationInteractor));

        // The location is not loaded here: loading it turns on relocate mode, which makes
        // map clicks move the owner's pin instead of selecting trucks. It should be loaded
        // when the owner opens Edit my truck (edit-truck-navigation).
        // locationFormView.loadLocation();
        return this;
    }

    /**
     * Adds the browse screen to the details pane and shows it: the truck list when no
     * truck is selected, and the selected truck's page otherwise.
     * Must be called after {@link #addMapView()} and {@link #addDetailsView()}.
     *
     * @return this builder
     */
    public AppBuilder addBrowseTrucksView() {
        truckListViewModel = new TruckListViewModel();
        truckDetailsViewModel = new TruckDetailsViewModel();
        browseTrucksView = new BrowseTrucksView(mapViewModel, viewManagerModel, detailsViewModel,
                truckListViewModel, truckDetailsViewModel);
        detailsView.addView(browseTrucksView, BrowseTrucksView.VIEW_NAME);

        detailsViewModel.getState().setCurrentViewName(BrowseTrucksView.VIEW_NAME);
        detailsViewModel.notifyStateChanged();
        return this;
    }

    /**
     * Adds the List Trucks and View Truck Details use cases to the browse screen.
     * Must be called after {@link #addBrowseTrucksView()}.
     *
     * @return this builder
     */
    public AppBuilder addBrowseTrucksUseCases() {
        final ListTrucksOutputBoundary listTrucksPresenter =
                new ListTrucksPresenter(truckListViewModel);
        final ListTrucksInputBoundary listTrucksInteractor =
                new ListTrucksInteractor(browseTrucksDataAccessObject, listTrucksPresenter);
        browseTrucksView.setListTrucksController(new ListTrucksController(listTrucksInteractor));

        final ViewTruckDetailsOutputBoundary viewTruckDetailsPresenter =
                new ViewTruckDetailsPresenter(truckDetailsViewModel);
        final ViewTruckDetailsInputBoundary viewTruckDetailsInteractor =
                new ViewTruckDetailsInteractor(browseTrucksDataAccessObject, viewTruckDetailsPresenter);
        browseTrucksView.setViewTruckDetailsController(
                new ViewTruckDetailsController(viewTruckDetailsInteractor));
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