package app;

import data_access.FileTruckDataAccessObject;
import data_access.InMemoryFoodTruckDataAccessObject;
import entities.*;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_menu_item.AddMenuItemController;
import interface_adapter.add_menu_item.AddMenuItemPresenter;
import interface_adapter.add_menu_item.AddMenuItemViewModel;
import interface_adapter.details.DetailsViewModel;
import interface_adapter.map.MapController;
import interface_adapter.map.MapPresenter;
import interface_adapter.map.MapViewModel;
import interface_adapter.reply_to_review.ReplyToReviewController;
import interface_adapter.reply_to_review.ReplyToReviewPresenter;
import interface_adapter.reply_to_review.ReplyToReviewViewModel;
import interface_adapter.sort_reviews.SortReviewsController;
import interface_adapter.sort_reviews.SortReviewsPresenter;
import interface_adapter.sort_reviews.SortReviewsViewModel;
import interface_adapter.test.TestViewModel;
import use_case.add_menu_item.AddMenuItemInputBoundary;
import use_case.add_menu_item.AddMenuItemInteractor;
import use_case.add_menu_item.AddMenuItemOutputBoundary;
import use_case.map.MapInputBoundary;
import use_case.map.MapInteractor;
import use_case.map.MapOutputBoundary;
import use_case.reply_to_review.ReplyToReviewInputBoundary;
import use_case.reply_to_review.ReplyToReviewInteractor;
import use_case.reply_to_review.ReplyToReviewViewOutputBoundary;
import use_case.sort_reviews.SortReviewsInputBoundary;
import use_case.sort_reviews.SortReviewsInteractor;
import use_case.sort_reviews.SortReviewsOutputBoundary;
import view.*;
import view.map.MapView;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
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
    // Temporary until signup/login exist: every action runs as this owner
    private static final String DEMO_OWNER = "owner";
    private static final String DEMO_TRUCK_NAME = "Food Truck 1";

    // DAOs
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

    private TestViewModel testViewModel;
    private TestView testView;

    private AddMenuItemViewModel addMenuItemViewModel;
    private AddMenuItemView addMenuItemView;

    private SortReviewsViewModel sortReviewsViewModel;
    private SortReviewsView sortReviewsView;

    private ReplyToReviewViewModel replyToReviewViewModel;
    private ReplyToReviewView replyToReviewView;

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

        // Temporary sample data until trucks can be registered through signup
        foodTruckDataAccessObject.addUser(new User(DEMO_OWNER, UserType.OWNER));
        final FoodTruck demoTruck = new FoodTruck("Food Truck 1",
                new Location(43.66, -79.39), List.of("Korean"), List.of());
        addSampleReviews(demoTruck);
        foodTruckDataAccessObject.addTruck(DEMO_OWNER, demoTruck);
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
     * @param other the score for every other category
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
     * Adds the Map and Details views to the application.
     *
     * @return this builder
     */

    public AppBuilder addMapView() {
        mapViewModel = new MapViewModel();
        mapView = new MapView(mapViewModel, viewManagerModel);

        detailsViewModel = new DetailsViewModel();
        detailsView = new DetailsView(detailsViewModel);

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
        replyToReviewView.setTruckName(DEMO_TRUCK_NAME);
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
        final ReplyToReviewViewOutputBoundary replyToReviewPresenter =
                new ReplyToReviewPresenter(replyToReviewViewModel);
        final ReplyToReviewInputBoundary replyToReviewInteractor =
                new ReplyToReviewInteractor(foodTruckDataAccessObject, replyToReviewPresenter);

        final ReplyToReviewController replyToReviewController =
                new ReplyToReviewController(replyToReviewInteractor);
        replyToReviewView.setController(replyToReviewController);
        return this;
    }

    /**
     * Builds the application window.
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

        final Dimension detailsSize = detailsView.getPreferredSize();
        detailsView.setMinimumSize(detailsSize);

        // prevents auto-resizing of window based on content dimensions of each pane
        mapView.setPreferredSize(new Dimension(0, 0));
        detailsView.setPreferredSize(new Dimension(0, 0));
        return dualPanePanel;
    }
}
