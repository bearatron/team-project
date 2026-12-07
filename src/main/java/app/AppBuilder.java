package app;

import data_access.*;
import entities.*;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_menu_item.AddMenuItemController;
import interface_adapter.add_menu_item.AddMenuItemPresenter;
import interface_adapter.add_menu_item.AddMenuItemViewModel;
import interface_adapter.cuisine_form.CuisineFormViewModel;
import interface_adapter.details.DetailsViewModel;
import interface_adapter.edit_cuisine.EditCuisineController;
import interface_adapter.edit_cuisine.EditCuisinePresenter;
import interface_adapter.edit_menu_item.EditMenuItemController;
import interface_adapter.edit_menu_item.EditMenuItemPresenter;
import interface_adapter.edit_truck_location.EditTruckLocationController;
import interface_adapter.edit_truck_location.EditTruckLocationPresenter;
import interface_adapter.location_form.LocationFormViewModel;
import interface_adapter.manage_menu.ManageMenuViewModel;
import interface_adapter.map.MapController;
import interface_adapter.map.MapPresenter;
import interface_adapter.map.MapViewModel;
import interface_adapter.remove_menu_item.RemoveMenuItemController;
import interface_adapter.remove_menu_item.RemoveMenuItemPresenter;
import interface_adapter.reply_to_review.ReplyToReviewController;
import interface_adapter.reply_to_review.ReplyToReviewPresenter;
import interface_adapter.reply_to_review.ReplyToReviewViewModel;
import interface_adapter.sort_reviews.SortReviewsController;
import interface_adapter.sort_reviews.SortReviewsPresenter;
import interface_adapter.sort_reviews.SortReviewsViewModel;
import interface_adapter.test.TestViewModel;
import interface_adapter.top_bar.TopBarViewModel;
import interface_adapter.view_owner_cuisine.ViewOwnerCuisineController;
import interface_adapter.view_owner_cuisine.ViewOwnerCuisinePresenter;
import interface_adapter.view_owner_location.ViewOwnerLocationController;
import interface_adapter.view_owner_location.ViewOwnerLocationPresenter;
import interface_adapter.view_owner_menu.ViewOwnerMenuController;
import interface_adapter.view_owner_menu.ViewOwnerMenuPresenter;
import use_case.add_menu_item.AddMenuItemInputBoundary;
import use_case.add_menu_item.AddMenuItemInteractor;
import use_case.add_menu_item.AddMenuItemOutputBoundary;
import use_case.edit_cuisine.EditCuisineInputBoundary;
import use_case.edit_cuisine.EditCuisineInteractor;
import use_case.edit_cuisine.EditCuisineOutputBoundary;
import use_case.edit_menu_item.EditMenuItemInputBoundary;
import use_case.edit_menu_item.EditMenuItemInteractor;
import use_case.edit_menu_item.EditMenuItemOutputBoundary;
import use_case.edit_truck_location.EditTruckLocationInputBoundary;
import use_case.edit_truck_location.EditTruckLocationInteractor;
import use_case.edit_truck_location.EditTruckLocationOutputBoundary;
import use_case.map.MapInputBoundary;
import use_case.map.MapInteractor;
import use_case.map.MapOutputBoundary;
import use_case.remove_menu_item.RemoveMenuItemInputBoundary;
import use_case.remove_menu_item.RemoveMenuItemInteractor;
import use_case.remove_menu_item.RemoveMenuItemOutputBoundary;
import use_case.reply_to_review.ReplyToReviewInputBoundary;
import use_case.reply_to_review.ReplyToReviewInteractor;
import use_case.reply_to_review.ReplyToReviewOutputBoundary;
import use_case.sort_reviews.SortReviewsInputBoundary;
import use_case.sort_reviews.SortReviewsInteractor;
import use_case.sort_reviews.SortReviewsOutputBoundary;
import use_case.view_owner_cuisine.ViewOwnerCuisineInputBoundary;
import use_case.view_owner_cuisine.ViewOwnerCuisineInteractor;
import use_case.view_owner_cuisine.ViewOwnerCuisineOutputBoundary;
import use_case.view_owner_location.ViewOwnerLocationInputBoundary;
import use_case.view_owner_location.ViewOwnerLocationInteractor;
import use_case.view_owner_location.ViewOwnerLocationOutputBoundary;
import use_case.view_owner_menu.ViewOwnerMenuInputBoundary;
import use_case.view_owner_menu.ViewOwnerMenuInteractor;
import use_case.view_owner_menu.ViewOwnerMenuOutputBoundary;
import view.*;
import view.map.MapView;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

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
    // Temporary until login is connected: every owner action runs as this seeded owner
    private static final String DEMO_OWNER = "blue_truck_owner";
    // The details pane's empty screen, shown when nothing else is open
    private static final String EMPTY_VIEW_NAME = "empty";

    // DAOs
    private final DataBase database;
    private final InMemoryCurrentUserDataAccessObject currentUserDataAccessObject;
    private final DatabaseMapDataAccessObject databaseMapDataAccessObject;
    private final DatabaseFoodTruckDataAccessObject foodTruckDataAccessObject;
    private final DatabaseOwnerTruckDataAccessObject ownerTruckDataAccessObject;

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

    private SortReviewsViewModel sortReviewsViewModel;
    private SortReviewsView sortReviewsView;

    private ReplyToReviewViewModel replyToReviewViewModel;
    private ReplyToReviewView replyToReviewView;

    private ManageMenuViewModel manageMenuViewModel;
    private ManageMenuView manageMenuView;

    private CuisineFormViewModel cuisineFormViewModel;
    private CuisineFormView cuisineFormView;
    private EditTruckView editTruckView;

    private LocationFormViewModel locationFormViewModel;
    private LocationFormView locationFormView;

    /** The details screen that was showing when the owner opened Edit my truck. */
    private String viewBeforeEditTruck = EMPTY_VIEW_NAME;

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
        foodTruckDataAccessObject.addUser(new User(DEMO_OWNER, UserType.OWNER));
        final FoodTruck demoTruck = new FoodTruck(DEMO_TRUCK_NAME,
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
        // Temporary until login is connected: the seeded demo owner is the logged-in user,
        // so the owner features can save their truck
        currentUserDataAccessObject.setCurrentUser(database.loadUser(DEMO_OWNER));
        foodTruckDataAccessObject = new DatabaseFoodTruckDataAccessObject(
                database, database, currentUserDataAccessObject);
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
     * Adds sample reviews to a truck. The last two reviews rate only OVERALL, so
     * it shows as "Not rated" when sorting by any other category.
     *
     * @param truck the truck to add the reviews to
     */
    private static void addSampleReviews(FoodTruck truck) {
        truck.addReview(Review.fromGoogleMaps("Soham", allRated(5, 4),
                "Great food", null, LocalDateTime.parse("2026-11-01T12:00")));
        truck.addReview(Review.fromGoogleMaps("Ethan", allRated(3, 2),
                "Not a good experience", null, LocalDateTime.parse("2026-11-10T12:00")));
        truck.addReview(Review.fromGoogleMaps("Clelia", allRated(4, 2),
                "Decent", null, LocalDateTime.parse("2026-11-20T12:00")));
        truck.addReview(Review.fromGoogleMaps("Joshua", Map.of(Category.OVERALL, 4),
                "Imported from Google Maps", null, LocalDateTime.parse("2026-11-25T12:00")));
        truck.addReview(Review.fromGoogleMaps("Gilbert", Map.of(Category.OVERALL, 4),
                "The hot dog was a great deal", null, LocalDateTime.parse("2026-11-26T12:00")));
    }

    /**
     * Builds a rating for every category: one score for OVERALL and another
     * for all the other categories.
     *
     * @param overall the score for OVERALL
     * @param other   the score for every other category
     * @return the ratings
     */
    private static Map<Category, Integer> allRated(int overall, int other) {
        final Map<Category, Integer> ratings = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            ratings.put(category, other);
        }
        ratings.put(Category.OVERALL, overall);
        return ratings;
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

        // An empty screen, shown at startup and whenever no other screen is open
        detailsView.addView(new JPanel(), EMPTY_VIEW_NAME);
        showDetailsScreen(EMPTY_VIEW_NAME);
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
            // Leave any owner-only screen, such as Edit my truck
            showDetailsScreen(EMPTY_VIEW_NAME);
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
     * The top bar's Edit my truck button opens it, and its Done button returns
     * to the screen that was open before.
     * Must be called after {@link #addTopBarView()} and {@link #addManageMenuView()}.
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

        // The top bar's Edit my truck button opens this screen; Done goes back
        topBarView.setEditTruckAction(() -> {
            final String currentView = detailsViewModel.getState().getCurrentViewName();
            if (!EditTruckView.VIEW_NAME.equals(currentView)) {
                viewBeforeEditTruck = currentView;
                editTruckView.loadTruck();
                showDetailsScreen(EditTruckView.VIEW_NAME);
            }
        });
        editTruckView.setOnDone(() -> showDetailsScreen(viewBeforeEditTruck));
        return this;
    }

    /**
     * Adds the View Owner Cuisine and Edit Cuisine use cases to the application.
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

        return this;
    }

    /**
     * Adds the View Owner Location and Edit Truck Location use cases to the
     * application, then loads the owner's truck (cuisines, location and menu)
     * into the Edit my truck screen. Loading the location also selects their
     * truck on the map and lets them move it.
     * Must be called after {@link #addMapView()}, {@link #addEditTruckView()}
     * and all other {@code add...UseCases()} methods.
     * and {@link #addCuisineUseCases()}.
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

        editTruckView.loadTruck();
        return this;
    }

    /**
     * Shows the given screen in the details pane.
     *
     * @param viewName the name the screen was added under
     */
    private void showDetailsScreen(String viewName) {
        detailsViewModel.getState().setCurrentViewName(viewName);
        detailsViewModel.notifyStateChanged();
    }

    /**
     * Adds the Sort Reviews view to the application.
     *
     * @return this builder
     */
    public AppBuilder addSortReviewsView() {
        sortReviewsViewModel = new SortReviewsViewModel();
        sortReviewsView = new SortReviewsView(sortReviewsViewModel);
        FoodTruck truck = foodTruckDataAccessObject.getTruckByOwner(DEMO_OWNER);
        sortReviewsView.setTruckName(truck.getName());
        detailsView.addView(sortReviewsView, SortReviewsViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Sort Reviews use case to the application.
     * Must be called after {@link #addSortReviewsView()}.
     *
     * @return this builder
     */
    public AppBuilder addSortReviewsUseCase() {
        final SortReviewsOutputBoundary sortReviewsPresenter =
                new SortReviewsPresenter(sortReviewsViewModel);
        final SortReviewsInputBoundary sortReviewsInteractor =
                new SortReviewsInteractor(foodTruckDataAccessObject, sortReviewsPresenter);

        final SortReviewsController sortReviewsController =
                new SortReviewsController(sortReviewsInteractor);
        sortReviewsView.setController(sortReviewsController);
        sortReviewsView.loadReviews();
        return this;
    }

    /**
     * Adds the Reply to Review view under the review table.
     * Must be called after {@link #addSortReviewsView()}.
     *
     * @return this builder
     */
    public AppBuilder addReplyToReviewView() {
        replyToReviewViewModel = new ReplyToReviewViewModel();
        replyToReviewView = new ReplyToReviewView(replyToReviewViewModel);
        replyToReviewView.setUsername(DEMO_OWNER);
        replyToReviewView.setTruckName(
                foodTruckDataAccessObject.getTruckByOwner(DEMO_OWNER).getName());
        sortReviewsView.setReplyView(replyToReviewView);
        return this;
    }

    /**
     * Adds the Reply to Review use case to the application.
     * Must be called after {@link #addReplyToReviewView()}.
     *
     * @return this builder
     */
    public AppBuilder addReplyToReviewUseCase() {
        final ReplyToReviewOutputBoundary replyToReviewPresenter =
                new ReplyToReviewPresenter(replyToReviewViewModel);
        final ReplyToReviewInputBoundary replyToReviewInteractor =
                new ReplyToReviewInteractor(foodTruckDataAccessObject, replyToReviewPresenter);

        final ReplyToReviewController replyToReviewController =
                new ReplyToReviewController(replyToReviewInteractor);
        replyToReviewView.setController(replyToReviewController);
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
