package app;

import data_access.*;
import entities.*;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_menu_item.AddMenuItemController;
import interface_adapter.add_menu_item.AddMenuItemPresenter;
import interface_adapter.add_menu_item.AddMenuItemViewModel;
import interface_adapter.authentication.AuthenticationPresenter;
import interface_adapter.authentication.AuthenticationViewModel;
import interface_adapter.authentication.LoginController;
import interface_adapter.authentication.LogoutController;
import interface_adapter.authentication.LogoutPresenter;
import interface_adapter.authentication.SignUpController;
import interface_adapter.authentication.SignUpPresenter;
import interface_adapter.create_truck.CreateTruckController;
import interface_adapter.create_truck.CreateTruckPresenter;
import interface_adapter.cuisine_form.CuisineFormViewModel;
import interface_adapter.details.DetailsViewModel;
import interface_adapter.edit_cuisine.EditCuisineController;
import interface_adapter.edit_cuisine.EditCuisinePresenter;
import interface_adapter.edit_menu_item.EditMenuItemController;
import interface_adapter.edit_menu_item.EditMenuItemPresenter;
import interface_adapter.edit_truck_location.EditTruckLocationController;
import interface_adapter.edit_truck_location.EditTruckLocationPresenter;
import interface_adapter.list_trucks.ListTrucksController;
import interface_adapter.list_trucks.ListTrucksPresenter;
import interface_adapter.location_form.LocationFormViewModel;
import interface_adapter.manage_menu.ManageMenuViewModel;
import interface_adapter.map.MapController;
import interface_adapter.map.MapPresenter;
import interface_adapter.map.MapViewModel;
import interface_adapter.map.MapViewModelListener;
import interface_adapter.post_review.PostReviewController;
import interface_adapter.post_review.PostReviewPresenter;
import interface_adapter.post_review.PostReviewViewModel;
import interface_adapter.remove_menu_item.RemoveMenuItemController;
import interface_adapter.remove_menu_item.RemoveMenuItemPresenter;
import interface_adapter.reply_to_review.ReplyToReviewController;
import interface_adapter.reply_to_review.ReplyToReviewPresenter;
import interface_adapter.reply_to_review.ReplyToReviewViewModel;
import interface_adapter.review_summary.ReviewSummaryController;
import interface_adapter.review_summary.ReviewSummaryPresenter;
import interface_adapter.review_summary.ReviewSummaryViewModel;
import interface_adapter.sort_reviews.SortReviewsController;
import interface_adapter.sort_reviews.SortReviewsPresenter;
import interface_adapter.sort_reviews.SortReviewsViewModel;
import interface_adapter.test.TestViewModel;
import interface_adapter.top_bar.TopBarViewModel;
import interface_adapter.truck_details.TruckDetailsViewModel;
import interface_adapter.truck_list.TruckListViewModel;
import interface_adapter.view_owner_cuisine.ViewOwnerCuisineController;
import interface_adapter.view_owner_cuisine.ViewOwnerCuisinePresenter;
import interface_adapter.view_owner_location.ViewOwnerLocationController;
import interface_adapter.view_owner_location.ViewOwnerLocationPresenter;
import interface_adapter.view_owner_menu.ViewOwnerMenuController;
import interface_adapter.view_owner_menu.ViewOwnerMenuPresenter;
import interface_adapter.view_truck_details.ViewTruckDetailsController;
import interface_adapter.view_truck_details.ViewTruckDetailsPresenter;
import use_case.add_menu_item.AddMenuItemInputBoundary;
import use_case.add_menu_item.AddMenuItemInteractor;
import use_case.add_menu_item.AddMenuItemOutputBoundary;
import use_case.create_truck.CreateTruckInputBoundary;
import use_case.create_truck.CreateTruckInteractor;
import use_case.edit_cuisine.EditCuisineInputBoundary;
import use_case.edit_cuisine.EditCuisineInteractor;
import use_case.edit_cuisine.EditCuisineOutputBoundary;
import use_case.edit_menu_item.EditMenuItemInputBoundary;
import use_case.edit_menu_item.EditMenuItemInteractor;
import use_case.edit_menu_item.EditMenuItemOutputBoundary;
import use_case.edit_truck_location.EditTruckLocationInputBoundary;
import use_case.edit_truck_location.EditTruckLocationInteractor;
import use_case.edit_truck_location.EditTruckLocationOutputBoundary;
import use_case.list_trucks.ListTrucksInputBoundary;
import use_case.list_trucks.ListTrucksInteractor;
import use_case.list_trucks.ListTrucksOutputBoundary;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInteractor;
import use_case.map.MapInputBoundary;
import use_case.map.MapInteractor;
import use_case.map.MapOutputBoundary;
import use_case.post_review.PostReviewInteractor;
import use_case.remove_menu_item.RemoveMenuItemInputBoundary;
import use_case.remove_menu_item.RemoveMenuItemInteractor;
import use_case.remove_menu_item.RemoveMenuItemOutputBoundary;
import use_case.reply_to_review.ReplyToReviewInputBoundary;
import use_case.reply_to_review.ReplyToReviewInteractor;
import use_case.reply_to_review.ReplyToReviewOutputBoundary;
import use_case.review_summary.ReviewSummaryInputBoundary;
import use_case.review_summary.ReviewSummaryInteractor;
import use_case.review_summary.ReviewSummaryOutBoundary;
import use_case.signup.SignUpInteractor;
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
import use_case.view_truck_details.ViewTruckDetailsInputBoundary;
import use_case.view_truck_details.ViewTruckDetailsInteractor;
import use_case.view_truck_details.ViewTruckDetailsOutputBoundary;
import view.*;
import view.map.MapView;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 * Builds the Swing app using the builder pattern.
 *
 * <p>The dual pane view is the only top-level card in {@code rootPanel}. It has the map on
 * the left and a {@link DetailsView} on the right. Login opens in a modal dialog from the
 * top bar.
 *
 * <p>Call the {@code addXView()} methods before the matching {@code addXUseCase()} methods,
 * and call {@link #build()} last.
 */
public class AppBuilder {
    static final double MAP_VIEW_SIZE = 0.5;
    // The details pane's empty screen, shown when nothing else is open
    private static final String EMPTY_VIEW_NAME = "empty";

    // DAOs
    private final DataBase database;
    private final InMemoryCurrentUserDataAccessObject currentUserDataAccessObject;
    private final DatabaseMapDataAccessObject databaseMapDataAccessObject;
    private final DatabaseReviewDataAccessObject reviewDataAccessObject;
    private final DatabaseFoodTruckDataAccessObject foodTruckDataAccessObject;
    private final DatabaseOwnerTruckDataAccessObject ownerTruckDataAccessObject;
    private final DatabaseBrowseTrucksDataAccessObject browseTrucksDataAccessObject;

    // Root view for app
    private final ViewManagerModel viewManagerModel;
    private final ViewManager viewManager;
    private final CardLayout rootLayout;
    private final JPanel rootPanel;
    private final AuthenticationViewModel authenticationViewModel =
            new AuthenticationViewModel();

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

    private LoginView loginView;
    private SignUpView signUpView;

    private SortReviewsViewModel sortReviewsViewModel;
    private SortReviewsView sortReviewsView;
    /** The Reviews tab's contents: the review summary above the Sort Reviews view. */
    private JPanel reviewsTabPanel;

    private ReviewSummaryViewModel reviewSummaryViewModel;
    private ReviewSummaryView reviewSummaryView;

    private ReplyToReviewViewModel replyToReviewViewModel;
    private ReplyToReviewView replyToReviewView;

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

    /** The screen the details pane returns to, such as after logging out. */
    private String homeViewName = EMPTY_VIEW_NAME;
    /** The details screen that was showing when the owner opened Edit my truck. */
    private String viewBeforeEditTruck = EMPTY_VIEW_NAME;
    /** The truck selected on the map when the owner opened Edit my truck, or null if none. */
    private String selectionBeforeEditTruck;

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
        reviewDataAccessObject = new DatabaseReviewDataAccessObject(database);

        foodTruckDataAccessObject = new DatabaseFoodTruckDataAccessObject(
                database, database, currentUserDataAccessObject);
        ownerTruckDataAccessObject = new DatabaseOwnerTruckDataAccessObject(database, database);
        browseTrucksDataAccessObject = new DatabaseBrowseTrucksDataAccessObject(database);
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

    /** Adds the login form that is shown from the top bar in a dialog. */
    public AppBuilder addLoginView() {
        loginView = new LoginView(authenticationViewModel);
        return this;
    }

    /** Connects login to the database user store and the current session. */
    public AppBuilder addLoginUseCase() {
        final LoginController loginController = new LoginController(new LoginInteractor(
                new DatabaseLoginDataAccessObject(database), currentUserDataAccessObject,
                new AuthenticationPresenter(authenticationViewModel, topBarViewModel)));
        loginView.setController(loginController);
        return this;
    }

    /** Adds the sign-up form shown from the guest top-bar card. */
    public AppBuilder addSignUpView() {
        signUpView = new SignUpView(authenticationViewModel);
        return this;
    }

    /** Connects registration to the same persistent user store used by login. */
    public AppBuilder addSignUpUseCase() {
        final SignUpController controller = new SignUpController(new SignUpInteractor(
                new DatabaseSignUpDataAccessObject(database), currentUserDataAccessObject,
                new SignUpPresenter(authenticationViewModel, topBarViewModel)));
        signUpView.setController(controller);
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

        topBarView.setLoginAction(this::openLoginDialog);
        topBarView.setSignupAction(this::openSignUpDialog);

        return this;
    }

    /** Creates the logout action for the shared authentication session. */
    public AppBuilder addLogoutUseCase() {
        final LogoutController logoutController = new LogoutController(new LogoutInteractor(
                currentUserDataAccessObject, new LogoutPresenter(authenticationViewModel, topBarViewModel)));
        topBarView.setLogoutAction(() -> {
            logoutController.execute();
            if (EditTruckView.VIEW_NAME.equals(
                    detailsViewModel.getState().getCurrentViewName())) {
                editTruckView.leave();
                restoreSelectionBeforeEditTruck();
            }
            showDetailsScreen(homeViewName);
        });
        return this;
    }

    private void openLoginDialog() {
        showAuthenticationDialog("Log in", loginView, new Dimension(420, 260),
                loginView::clearTransientState, close -> {
                    loginView.setCloseAction(close);
                    loginView.setSignUpAction(() -> {
                        close.run();
                        SwingUtilities.invokeLater(this::openSignUpDialog);
                    });
                });
    }

    private void openSignUpDialog() {
        showAuthenticationDialog("Create account", signUpView, new Dimension(500, 360),
                signUpView::clearTransientState, signUpView::setCloseAction);
        final User user = currentUserDataAccessObject.getCurrentUser();
        if (user != null && user.getUserType() == UserType.OWNER) {
            viewManagerModel.notifyViewChanged();
        }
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

        addMenuItemViewModel = new AddMenuItemViewModel();
        addMenuItemView = new AddMenuItemView(addMenuItemViewModel);
        manageMenuView.setAddMenuItemView(addMenuItemView);
        return this;
    }

    /**
     * Adds the View Owner Menu, Add Menu Item, Edit Menu Item and Remove Menu
     * Item use cases to the application.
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

        return this;
    }

    /**
     * Adds the owner's Edit my truck screen to the details pane: the Edit
     * Details section on top and the Manage Menu view below it.
     * The top bar opens the editor for owners with a truck or the creation dialog for others.
     * Done returns to the screen that was open before.
     * Must be called after {@link #addTopBarView()} and {@link #addManageMenuView()}.
     *
     * @return this builder
     */
    public AppBuilder addEditTruckView() {
        cuisineFormViewModel = new CuisineFormViewModel();
        cuisineFormView = new CuisineFormView(cuisineFormViewModel);

        locationFormViewModel = new LocationFormViewModel();
        locationFormView = new LocationFormView(locationFormViewModel);
        mapView.setLocationFormViewModel(locationFormViewModel);

        editTruckView = new EditTruckView(cuisineFormView, locationFormView,
                manageMenuView, manageMenuViewModel);
        detailsView.addView(editTruckView, EditTruckView.VIEW_NAME);

        topBarView.setEditTruckAction(this::openOwnerTruckAction);
        authenticationViewModel.addListener(this::updateOwnerTruckAction);
        editTruckView.setOnDone(() -> {
            restoreSelectionBeforeEditTruck();
            showDetailsScreen(viewBeforeEditTruck);
        });
        return this;
    }

    private void updateOwnerTruckAction() {
        final User owner = currentUserDataAccessObject.getCurrentUser();
        if (owner != null && owner.getUserType() == UserType.OWNER) {
            try {
                topBarView.setOwnerTruckAssigned(ownerHasTruck(owner));
            } catch (RuntimeException error) {
                // Leave the action available so the user can retry the lookup.
                topBarView.setOwnerTruckAssigned(true);
            }
        }
    }

    private boolean ownerHasTruck(User owner) {
        return ownerTruckDataAccessObject.getTruckByOwner(owner.getUserName()) != null;
    }

    private void openOwnerTruckAction() {
        final User owner = currentUserDataAccessObject.getCurrentUser();
        final String currentView = detailsViewModel.getState().getCurrentViewName();
        if (owner == null || owner.getUserType() != UserType.OWNER
                || EditTruckView.VIEW_NAME.equals(currentView)) {
            return;
        }

        final boolean assigned;
        try {
            assigned = ownerHasTruck(owner);
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(topBarView, "Could not check your truck. Please try again.",
                    "My truck", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!assigned) {
            openCreateTruckDialog();
            return;
        }

        final String username = owner.getUserName();
        cuisineFormView.setUsername(username);
        manageMenuView.setUsername(username);
        addMenuItemView.setUsername(username);
        locationFormView.setUsername(username);
        viewBeforeEditTruck = currentView;
        // Loading the owner's location selects their truck on the map.
        selectionBeforeEditTruck = mapViewModel.getState().getSelectedTruckName();
        editTruckView.loadTruck();
        showDetailsScreen(EditTruckView.VIEW_NAME);
    }

    private void openCreateTruckDialog() {
        final Window window = SwingUtilities.getWindowAncestor(topBarView);
        final CreateTruckDialog dialog = new CreateTruckDialog(window);
        final CreateTruckPresenter presenter = new CreateTruckPresenter(dialog::truckCreated, dialog::showError);
        final CreateTruckInputBoundary interactor = new CreateTruckInteractor(
                currentUserDataAccessObject, new DatabaseCreateTruckDataAccessObject(database), presenter);
        dialog.setController(new CreateTruckController(interactor));
        if (dialog.showDialog() != null) {
            viewManagerModel.notifyViewChanged();
        }
        updateOwnerTruckAction();
    }

    /**
     * Adds the View Owner Cuisine and Edit Cuisine use cases to the application.
     * Must be called after {@link #addEditTruckView()}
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
     * application. Opening the Edit my truck screen loads the owner's location,
     * which also selects their truck on the map and lets them move it.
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

        homeViewName = BrowseTrucksView.VIEW_NAME;
        showDetailsScreen(BrowseTrucksView.VIEW_NAME);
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
     * Selects the truck that was selected on the map before the owner opened Edit my truck,
     * or clears the selection if none was. Opening Edit my truck selects the owner's truck,
     * so without this the browse screen would come back on the owner's truck page.
     */
    private void restoreSelectionBeforeEditTruck() {
        mapViewModel.getState().setSelectedTruckName(selectionBeforeEditTruck);
        mapViewModel.notifySelectionChanged();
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
     * Shows the sort review screen in the details pane.
     */
    public AppBuilder addSortReviewsView() {
        sortReviewsViewModel = new SortReviewsViewModel();
        sortReviewsView = new SortReviewsView(sortReviewsViewModel);

        // Wrap Sort Reviews so the review summary can be added above it
        reviewsTabPanel = new JPanel(new BorderLayout());
        reviewsTabPanel.add(sortReviewsView, BorderLayout.CENTER);
        browseTrucksView.setReviewsPanel(reviewsTabPanel);

        // whenever a truck is selected on the map or in the list, show its reviews
        mapViewModel.addListener(new MapViewModelListener() {
            @Override
            public void stateChanged() {
            }

            @Override
            public void selectionChanged() {
                showReviewsForSelectedTruck();
            }
        });
        return this;
    }

    /**
     * Points the reviews and reply views at the selected truck and reloads its reviews.
     */
    private void showReviewsForSelectedTruck() {
        final String truckName = mapViewModel.getState().getSelectedTruckName();
        if (truckName == null) {
            return;
        }
        sortReviewsView.setTruckName(truckName);
        if (replyToReviewView != null) {
            replyToReviewView.setTruckName(truckName);
            replyToReviewView.setSelectedReview(null);
            replyToReviewView.clearMessage();
        }
        if (reviewSummaryView != null) {
            reviewSummaryView.setTruckName(truckName);
        }
        sortReviewsView.loadReviews();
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
        return this;
    }

    /**
     * Adds the Review Summary view to the top of the Reviews tab.
     * Must be called after {@link #addSortReviewsView()}.
     *
     * @return this builder
     */
    public AppBuilder addReviewSummaryView() {
        reviewSummaryViewModel = new ReviewSummaryViewModel();
        reviewSummaryView = new ReviewSummaryView(reviewSummaryViewModel);
        reviewsTabPanel.add(reviewSummaryView, BorderLayout.NORTH);
        return this;
    }

    /**
     * Adds the Review Summary use case to the application.
     * Must be called after {@link #addReviewSummaryView()}.
     *
     * @return this builder
     */
    public AppBuilder addReviewSummaryUseCase() {
        final ReviewSummaryOutBoundary reviewSummaryPresenter =
                new ReviewSummaryPresenter(reviewSummaryViewModel);
        final ReviewSummaryInputBoundary reviewSummaryInteractor = new ReviewSummaryInteractor(
                new DatabaseReviewSummaryDataAccessObject(database),
                new GeminiReviewSummarizerDataAccessObject(),
                reviewSummaryPresenter);

        final ReviewSummaryController reviewSummaryController =
                new ReviewSummaryController(reviewSummaryInteractor);
        reviewSummaryView.setController(reviewSummaryController);
        return this;
    }

    /**
     * Wires the post and edit dialog into the existing reviews screen.
     *
     * @return this builder
     */
    public AppBuilder addPostReviewUseCase() {
        final PostReviewViewModel reviewModel = new PostReviewViewModel();
        final PostReviewController controller = new PostReviewController(new PostReviewInteractor(
                reviewDataAccessObject, currentUserDataAccessObject, new PostReviewPresenter(reviewModel)));
        final PostReviewView reviewForm = new PostReviewView(reviewModel);
        reviewForm.setController(controller);
        sortReviewsView.setOnWriteReview(truckName -> {
            controller.openForm(truckName);
            if (reviewModel.getState().isError()) {
                JOptionPane.showMessageDialog(sortReviewsView, reviewModel.getState().getMessage(),
                        "Review", JOptionPane.ERROR_MESSAGE);
            } else {
                final String action = reviewModel.getState().getDraft().editing()
                        ? "Edit review for " : "Write a review for ";
                showPostReviewDialog(reviewForm, action + truckName);
            }
        });
        authenticationViewModel.addListener(this::updateWriteReviewAvailability);
        updateWriteReviewAvailability();
        return this;
    }

    private void updateWriteReviewAvailability() {
        final User user = currentUserDataAccessObject.getCurrentUser();
        sortReviewsView.setWriteReviewAvailable(user != null && user.getUserType() == UserType.REVIEWER);
    }

    private void showPostReviewDialog(PostReviewView reviewForm, String title) {
        final JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(sortReviewsView),
                title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(reviewForm);
        reviewForm.setCloseAction(dialog::dispose);
        reviewForm.setOnReviewPosted(() -> {
            dialog.dispose();
            sortReviewsView.loadReviews();
            if (reviewSummaryView != null) {
                // The summary no longer covers every review, so clear it
                reviewSummaryView.setTruckName(mapViewModel.getState().getSelectedTruckName());
            }
        });
        dialog.getRootPane().registerKeyboardAction(event -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        try {
            dialog.pack();
            dialog.setLocationRelativeTo(sortReviewsView);
            dialog.setVisible(true);
        } finally {
            reviewForm.setCloseAction(() -> { });
            reviewForm.setOnReviewPosted(() -> { });
            dialog.dispose();
        }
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
        authenticationViewModel.addListener(this::updateReplyUser);
        updateReplyUser();
        sortReviewsView.setReplyView(replyToReviewView);
        return this;
    }

    /**
     * Shows the reply box only to owners, and replies as whoever is logged in.
     */
    private void updateReplyUser() {
        final User user = currentUserDataAccessObject.getCurrentUser();
        final boolean isOwner = user != null && user.getUserType() == UserType.OWNER;
        replyToReviewView.setUsername(isOwner ? user.getUserName() : "");
        replyToReviewView.setVisible(isOwner);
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
     * Builds the main window and shows the dual pane view, with login available from the top bar.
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

    private void showAuthenticationDialog(String title, JPanel form, Dimension minimumSize,
                                          Runnable clearTransientState, Consumer<Runnable> bindCloseAction) {
        final Window owner = SwingUtilities.getWindowAncestor(topBarView);
        if (owner == null || !owner.isShowing()) {
            return;
        }

        // A new native window prevents macOS from showing the previous dialog's saved frame.
        clearTransientState.run();
        final JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(form);
        dialog.setMinimumSize(minimumSize);

        final Runnable close = () -> {
            clearTransientState.run();
            dialog.dispose();
        };
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                clearTransientState.run();
            }
        });
        dialog.getRootPane().registerKeyboardAction(event -> close.run(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        bindCloseAction.accept(close);
        try {
            dialog.pack();
            dialog.setLocationRelativeTo(topBarView);
            dialog.setVisible(true);
        } finally {
            bindCloseAction.accept(() -> { });
            if (dialog.isDisplayable()) {
                close.run();
            }
        }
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
