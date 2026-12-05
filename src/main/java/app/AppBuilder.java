package app;

import data_access.DataBase;
import data_access.FileAccountDataAccessObject;
import data_access.FileReviewDataAccessObject;
import data_access.FileTruckDataAccessObject;
import data_access.InMemoryCurrentUserDataAccessObject;
import data_access.InMemoryFoodTruckDataAccessObject;
import data_access.SqliteReviewDataAccessObject;
import entities.FoodTruck;
import entities.Location;
import entities.User;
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
import interface_adapter.details.*;
import interface_adapter.map.*;
import interface_adapter.post_review.PostReviewController;
import interface_adapter.post_review.PostReviewPresenter;
import interface_adapter.post_review.PostReviewViewModel;
import interface_adapter.reviews.ReviewBrowserController;
import interface_adapter.reviews.ReviewBrowserPresenter;
import interface_adapter.reviews.ReviewBrowserViewModel;
import interface_adapter.test.TestViewModel;
import use_case.add_menu_item.*;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInteractor;
import use_case.map.*;
import use_case.post_review.PostReviewInteractor;
import use_case.signup.SignUpInteractor;
import use_case.view_reviews.ViewReviewsInteractor;
import view.*;
import view.map.MapView;

import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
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
    private final FileAccountDataAccessObject accountDataAccessObject;
    private final SqliteReviewDataAccessObject reviewDataAccessObject;
    final FileTruckDataAccessObject fileTruckDataAccessObject;
    private final InMemoryFoodTruckDataAccessObject foodTruckDataAccessObject =
            new InMemoryFoodTruckDataAccessObject();

    // Root view for app
    private final ViewManagerModel viewManagerModel;
    private final ViewManager viewManager;
    private final CardLayout rootLayout;
    private final JPanel rootPanel;
    private final AuthenticationViewModel authenticationViewModel =
            new AuthenticationViewModel();
    private final AuthenticationPresenter authenticationPresenter;

    // dual panel: left = map, right = details
    private MapViewModel mapViewModel;
    private MapView mapView;
    private DetailsViewModel detailsViewModel;
    private DetailsView detailsView;

    private TestViewModel testViewModel;
    private TestView testView;

    private AddMenuItemViewModel addMenuItemViewModel;
    private AddMenuItemView addMenuItemView;

    private PostReviewViewModel postReviewViewModel;
    private PostReviewView postReviewView;

    private ReviewBrowserViewModel reviewBrowserViewModel;
    private ReviewBrowserView reviewBrowserView;

    private LoginView loginView;

    private SignUpView signUpView;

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
        authenticationPresenter = new AuthenticationPresenter(authenticationViewModel,
                viewManagerModel);

        database = new DataBase("./database/app_database.db");
        database.initialize();
        currentUserDataAccessObject = new InMemoryCurrentUserDataAccessObject();
        final Path applicationData = Path.of(System.getProperty("user.home"),
                ".food-truck-finder");
        accountDataAccessObject = new FileAccountDataAccessObject(
                applicationData.resolve("accounts.properties"));
        reviewDataAccessObject = new SqliteReviewDataAccessObject(
                applicationData.resolve("reviews.sqlite"));
        final Path legacyReviews = applicationData.resolve("reviews.properties");
        if (Files.exists(legacyReviews)) {
            reviewDataAccessObject.importLegacyReviews(
                    new FileReviewDataAccessObject(legacyReviews).findAllReviews());
        }
        fileTruckDataAccessObject = new FileTruckDataAccessObject("locations.csv");

        // Temporary sample data until trucks can be registered through signup
        foodTruckDataAccessObject.addTruck(DEMO_OWNER, new FoodTruck("Food Truck 1",
                new Location(43.66, -79.39), List.of("Korean"), List.of()));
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
     * Adds the guest-accessible card for browsing saved reviews.
     *
     * @return this builder
     */
    public AppBuilder addReviewBrowserView() {
        reviewBrowserViewModel = new ReviewBrowserViewModel();
        reviewBrowserView = new ReviewBrowserView(reviewBrowserViewModel,
                authenticationViewModel, getTruckNames());
        detailsView.addNavigableView(reviewBrowserView, ReviewBrowserViewModel.VIEW_NAME,
                "Reviews");
        return this;
    }

    /**
     * Adds the card for creating and editing reviews.
     *
     * @return this builder
     */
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
        return Stream.concat(fileTruckDataAccessObject.getAllTruckMapInfo().stream()
                        .map(TruckMapInfo::name), Stream.of("Food Truck 1"))
                .distinct().toList();
    }

    /** Adds the login screen to the top-level view manager. */
    public AppBuilder addLoginView() {
        loginView = new LoginView(authenticationViewModel, viewManagerModel);
        rootPanel.add(loginView, AppViewName.LOGIN.toString());
        return this;
    }

    /** Connects the login screen to account storage and the current session. */
    public AppBuilder addLoginUseCase() {
        final LoginController loginController = new LoginController(new LoginInteractor(
                accountDataAccessObject, currentUserDataAccessObject, authenticationPresenter));
        loginView.setController(loginController);
        return this;
    }

    /** Adds the sign-up screen to the top-level view manager. */
    public AppBuilder addSignUpView() {
        signUpView = new SignUpView(authenticationViewModel, viewManagerModel);
        rootPanel.add(signUpView, AppViewName.SIGNUP.toString());
        return this;
    }

    /** Connects registration to account storage and the current session. */
    public AppBuilder addSignUpUseCase() {
        final SignUpController signUpController = new SignUpController(new SignUpInteractor(
                accountDataAccessObject, currentUserDataAccessObject,
                new SignUpPresenter(authenticationViewModel, viewManagerModel)));
        signUpView.setController(signUpController);
        return this;
    }

    /** Creates the logout action for the shared authentication session. */
    public AppBuilder addLogoutUseCase() {
        logoutController = new LogoutController(new LogoutInteractor(currentUserDataAccessObject,
                new LogoutPresenter(authenticationViewModel, viewManagerModel)));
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
     * Connects review posting and editing to SQLite persistence.
     *
     * @return this builder
     */
    public AppBuilder addPostReviewUseCase() {
        final PostReviewPresenter presenter = new PostReviewPresenter(postReviewViewModel);
        final PostReviewInteractor interactor = new PostReviewInteractor(reviewDataAccessObject,
                currentUserDataAccessObject, presenter);
        postReviewView.setController(new PostReviewController(interactor));
        return this;
    }

    /**
     * Connects the review browser to persisted review data.
     *
     * @return this builder
     */
    public AppBuilder addReviewBrowserUseCase() {
        final ReviewBrowserPresenter presenter = new ReviewBrowserPresenter(
                reviewBrowserViewModel);
        final ViewReviewsInteractor interactor = new ViewReviewsInteractor(
                reviewDataAccessObject, presenter);
        reviewBrowserView.setController(new ReviewBrowserController(interactor));
        reviewBrowserView.onShown();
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

        viewManagerModel.setState(AppViewName.LOGIN);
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
