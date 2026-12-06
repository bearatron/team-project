package app;

import data_access.*;
import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import entities.UserType;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_menu_item.*;
import interface_adapter.authentication.AuthenticationPresenter;
import interface_adapter.authentication.AuthenticationViewModel;
import interface_adapter.authentication.LoginController;
import interface_adapter.authentication.LogoutController;
import interface_adapter.authentication.LogoutPresenter;
import interface_adapter.authentication.SignUpController;
import interface_adapter.authentication.SignUpPresenter;
import interface_adapter.cuisine_form.*;
import interface_adapter.details.*;
import interface_adapter.edit_cuisine.*;
import interface_adapter.edit_menu_item.*;
import interface_adapter.manage_menu.ManageMenuViewModel;
import interface_adapter.map.*;
import interface_adapter.post_review.PostReviewController;
import interface_adapter.post_review.PostReviewPresenter;
import interface_adapter.post_review.PostReviewViewModel;
import interface_adapter.remove_menu_item.*;
import interface_adapter.reviews.ReviewBrowserController;
import interface_adapter.reviews.ReviewBrowserPresenter;
import interface_adapter.reviews.ReviewBrowserViewModel;
import interface_adapter.test.TestViewModel;
import interface_adapter.top_bar.TopBarViewModel;
import interface_adapter.view_owner_cuisine.*;
import interface_adapter.view_owner_menu.*;
import use_case.add_menu_item.*;
import use_case.edit_cuisine.*;
import use_case.edit_menu_item.*;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInteractor;
import use_case.map.*;
import use_case.post_review.PostReviewInteractor;
import use_case.remove_menu_item.*;
import use_case.signup.SignUpInteractor;
import use_case.view_owner_cuisine.*;
import use_case.view_owner_menu.*;
import use_case.view_reviews.ViewReviewsInteractor;
import view.*;
import view.map.MapView;

import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;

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
    // Temporary until signup/login exist: every action runs as this owner
    private static final String DEMO_OWNER = "owner";

    // DAOs
    private final DataBase database;
    private final InMemoryCurrentUserDataAccessObject currentUserDataAccessObject;
    private final DatabaseMapDataAccessObject databaseMapDataAccessObject;
    private final DatabaseReviewDataAccessObject reviewDataAccessObject;
    private final InMemoryFoodTruckDataAccessObject foodTruckDataAccessObject =
            new InMemoryFoodTruckDataAccessObject();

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

    private PostReviewViewModel postReviewViewModel;
    private PostReviewView postReviewView;

    private ReviewBrowserViewModel reviewBrowserViewModel;
    private ReviewBrowserView reviewBrowserView;

    private TestViewModel testViewModel;
    private TestView testView;

    private AddMenuItemViewModel addMenuItemViewModel;
    private AddMenuItemView addMenuItemView;

    private LoginView loginView;
    private JDialog loginDialog;
    private SignUpView signUpView;
    private JDialog signUpDialog;

    private ManageMenuViewModel manageMenuViewModel;
    private ManageMenuView manageMenuView;

    private CuisineFormViewModel cuisineFormViewModel;
    private CuisineFormView cuisineFormView;
    private EditTruckView editTruckView;

    private LogoutController logoutController;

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

        DatabaseSeeder seeder = new DatabaseSeeder(
                database, database, "/food_trucks.csv");
        // seeder.clearFoodTrucks();
        seeder.seed();

        currentUserDataAccessObject = new InMemoryCurrentUserDataAccessObject();
        databaseMapDataAccessObject = new DatabaseMapDataAccessObject(database);
        reviewDataAccessObject = new DatabaseReviewDataAccessObject(database);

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
                new DatabaseLoginDataAccessObject(database), currentUserDataAccessObject,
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

        // Login dialog is attached after the owner frame is created in build().
        topBarView.setLoginAction(() -> {
            if (loginDialog != null) {
                loginDialog.setLocationRelativeTo(topBarView);
                loginDialog.setVisible(true);
            }
        });
        topBarView.setSignupAction(() -> {
            if (signUpDialog != null) {
                signUpDialog.setLocationRelativeTo(topBarView);
                signUpDialog.setVisible(true);
            }
        });

        return this;
    }

    /** Adds the card for browsing reviews from the shared database. */
    public AppBuilder addReviewBrowserView() {
        reviewBrowserViewModel = new ReviewBrowserViewModel();
        reviewBrowserView = new ReviewBrowserView(reviewBrowserViewModel,
                authenticationViewModel, getTruckNames());
        detailsView.addNavigableView(reviewBrowserView, ReviewBrowserViewModel.VIEW_NAME,
                "Reviews");
        return this;
    }

    /** Adds the card for posting or editing the signed-in reviewer's review. */
    public AppBuilder addPostReviewView() {
        postReviewViewModel = new PostReviewViewModel();
        postReviewView = new PostReviewView(postReviewViewModel, getTruckNames());
        detailsView.addNavigableView(postReviewView, PostReviewViewModel.VIEW_NAME,
                "Write a review");
        reviewBrowserView.setWriteReviewAction(truckName -> {
            postReviewView.prepareForNewReview(truckName);
            detailsView.showView(PostReviewViewModel.VIEW_NAME);
        });
        reviewBrowserView.setEditReviewAction((truckName, review) -> {
            postReviewView.prepareForEdit(truckName, review);
            detailsView.showView(PostReviewViewModel.VIEW_NAME);
        });
        return this;
    }

    private List<String> getTruckNames() {
        return databaseMapDataAccessObject.getAllTruckMapInfo().stream()
                .map(TruckMapInfo::name).toList();
    }

    /** Creates the logout action for the shared authentication session. */
    public AppBuilder addLogoutUseCase() {
        logoutController = new LogoutController(new LogoutInteractor(currentUserDataAccessObject,
                new LogoutPresenter(authenticationViewModel, topBarViewModel)));
        topBarView.setLogoutAction(logoutController::execute);
        return this;
    }

    /** Connects the review browser to the shared review tables. */
    public AppBuilder addReviewBrowserUseCase() {
        final ReviewBrowserPresenter presenter = new ReviewBrowserPresenter(
                reviewBrowserViewModel);
        final ViewReviewsInteractor interactor = new ViewReviewsInteractor(
                reviewDataAccessObject, presenter);
        reviewBrowserView.setController(new ReviewBrowserController(interactor));
        reviewBrowserView.onShown();
        return this;
    }

    /** Connects review submission and editing to persistent storage. */
    public AppBuilder addPostReviewUseCase() {
        final PostReviewPresenter presenter = new PostReviewPresenter(postReviewViewModel);
        final PostReviewInteractor interactor = new PostReviewInteractor(reviewDataAccessObject,
                currentUserDataAccessObject, presenter);
        postReviewView.setController(new PostReviewController(interactor));
        return this;
    }

    /**
     * Returns the logout controller for the account navigation component.
     *
     * @return logout controller
     * @throws IllegalStateException if {@link #addLogoutUseCase()} has not been called
     */
    public LogoutController getLogoutController() {
        if (logoutController == null) {
            throw new IllegalStateException("Add the logout use case before requesting its controller.");
        }
        return logoutController;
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

        loginDialog = new JDialog(application, "Log in", Dialog.ModalityType.APPLICATION_MODAL);
        loginDialog.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
        loginDialog.setContentPane(loginView);
        loginDialog.setMinimumSize(new Dimension(420, 260));
        loginDialog.pack();
        loginView.setCloseAction(() -> loginDialog.setVisible(false));

        signUpDialog = new JDialog(application, "Create account",
                Dialog.ModalityType.APPLICATION_MODAL);
        signUpDialog.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
        signUpDialog.setContentPane(signUpView);
        signUpDialog.setMinimumSize(new Dimension(500, 360));
        signUpDialog.pack();
        signUpView.setCloseAction(() -> signUpDialog.setVisible(false));
        loginView.setSignUpAction(() -> {
            loginDialog.setVisible(false);
            signUpDialog.setLocationRelativeTo(topBarView);
            signUpDialog.setVisible(true);
        });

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
