package app;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.ui.FlatLineBorder;
import data_access.FileTruckDataAccessObject;
import data_access.LocalImageStorage;
import entities.Category;
import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import entities.Review;
import entities.User;
import entities.UserType;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.details.DetailsViewModel;
import interface_adapter.details.DetailsViewName;
import interface_adapter.import_google_reviews.ImportGoogleReviewsController;
import interface_adapter.import_google_reviews.ImportGoogleReviewsPresenter;
import interface_adapter.import_google_reviews.ImportGoogleReviewsViewModel;
import interface_adapter.map.MapController;
import interface_adapter.map.MapPresenter;
import interface_adapter.map.MapViewModel;
import interface_adapter.map.MapViewModelListener;
import interface_adapter.post_review.PostReviewController;
import interface_adapter.post_review.PostReviewPresenter;
import interface_adapter.post_review.PostReviewViewModel;
import use_case.import_google_reviews.ImportGoogleReviewsInteractor;
import use_case.map.MapInteractor;
import use_case.map.TruckMapInfo;
import use_case.post_review.PostReviewInteractor;
import view.DetailsView;
import view.ViewManager;
import view.map.MapView;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

/**
 * TEMPORARY TEST UI for the team to try the review use cases by hand; not
 * meant to be merged into main as-is. Run this class's main method.
 *
 * <p>Runs Ethan's dual-pane app (his map, view manager and details pane from
 * PR #65) with the review use cases plugged into the details pane, so Post a
 * Review, Attach Images and Import Google Maps Reviews can be tried by hand.
 * Built the same way as his {@code AppBuilder}. Google Maps is faked by
 * {@link DemoGoogleMapsReviewGateway}; the map tiles need an internet
 * connection, like in Ethan's app.
 */
public final class ReviewTestApp {

    private static final double MAP_VIEW_SIZE = 0.6;

    /** Who the tester can act as, with the username each one uses. */
    private static final String[][] TEST_USERS = {
        {"alice", "alice - reviewer"},
        {"bob", "bob - reviewer"},
        {"olivia", "olivia - owns The Blue Truck"},
        {"noah", "noah - owner, no truck"},
        {"nobody", "nobody - not signed up"},
    };

    private final TestSession session = new TestSession();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final MapViewModel mapViewModel = new MapViewModel();
    private final DetailsViewModel detailsViewModel = new DetailsViewModel();
    private final Map<DetailsViewName, TestCards.Card> cards = new EnumMap<>(DetailsViewName.class);
    private final FileTruckDataAccessObject truckFile =
            new FileTruckDataAccessObject("locations.csv");

    /**
     * Opens the test app.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JFrame frame = createFrame();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /**
     * Builds the test app's window without showing it.
     *
     * @return the window
     */
    public static JFrame createFrame() {
        setUpLookAndFeel();
        return new ReviewTestApp().build();
    }

    private static void setUpLookAndFeel() {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ToggleButton.tab.underlineColor", TestUi.ACCENT);
        UIManager.put("ToggleButton.tab.underlineHeight", 3);
    }

    private JFrame build() {
        seedTestData();

        // Ethan's root view manager, with the dual pane as the only view for now
        final CardLayout rootLayout = new CardLayout();
        final JPanel rootPanel = new JPanel(rootLayout);
        new ViewManager(rootPanel, rootLayout, viewManagerModel);

        // Ethan's map and View trucks on map use case
        final MapView mapView = new MapView(mapViewModel, viewManagerModel);
        mapView.setMapController(new MapController(
                new MapInteractor(truckFile, new MapPresenter(mapViewModel))));

        // Ethan's details pane, with the review cards in it
        final DetailsView detailsView = new DetailsView(detailsViewModel);
        addCards(detailsView);

        final JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);
        right.add(buildTopBar(), BorderLayout.NORTH);
        detailsView.setOpaque(false);
        right.add(detailsView, BorderLayout.CENTER);

        // Keep the map selection and the details pane in sync
        mapViewModel.addListener(new MapViewModelListener() {
            @Override
            public void stateChanged() {
                cards.get(DetailsViewName.TRUCK_LIST).refresh();
            }

            @Override
            public void selectionChanged() {
                onTruckSelected(mapViewModel.getState().getSelectedTruckId());
            }
        });
        session.addListener(() -> currentCard().refresh());

        rootPanel.add(buildDualPane(mapView, right), AppViewName.DUAL_PANE.toString());
        final JFrame frame = new JFrame("UofT Food Truck Finder - review use cases test UI");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(960, 540));
        frame.setSize(new Dimension(1200, 740));
        frame.add(rootPanel);

        // Showing the dual pane makes Ethan's map load the trucks
        viewManagerModel.setState(AppViewName.DUAL_PANE);
        viewManagerModel.notifyViewChanged();
        navigate(DetailsViewName.TRUCK_LIST);
        return frame;
    }

    private void addCards(DetailsView detailsView) {
        final PostReviewViewModel postReviewViewModel = new PostReviewViewModel();
        final PostReviewController postReviewController = new PostReviewController(
                new PostReviewInteractor(session.dataAccess,
                        new LocalImageStorage(createImageFolder()),
                        new PostReviewPresenter(postReviewViewModel)));
        final ImportGoogleReviewsViewModel importViewModel = new ImportGoogleReviewsViewModel();
        final ImportGoogleReviewsController importController = new ImportGoogleReviewsController(
                new ImportGoogleReviewsInteractor(session.dataAccess,
                        new DemoGoogleMapsReviewGateway(),
                        new ImportGoogleReviewsPresenter(importViewModel)));

        final Runnable showAllTrucks = () -> selectTruck(null);
        cards.put(DetailsViewName.TRUCK_LIST,
                new TestCards.TruckListCard(session, this::selectTruck));
        cards.put(DetailsViewName.TRUCK_OVERVIEW,
                new TestCards.OverviewCard(session, this::navigate, showAllTrucks));
        cards.put(DetailsViewName.TRUCK_MENU,
                new TestCards.MenuCard(session, this::navigate, showAllTrucks));
        cards.put(DetailsViewName.TRUCK_REVIEWS, new TestCards.ReviewsCard(session, this::navigate,
                showAllTrucks, postReviewController, postReviewViewModel));
        cards.put(DetailsViewName.EDIT_TRUCK, new TestCards.EditTruckCard(session, this::navigate,
                showAllTrucks, importController, importViewModel));
        cards.forEach((name, card) -> {
            card.component().setOpaque(false);
            detailsView.addView((JPanel) card.component(), name);
        });
    }

    private JPanel buildTopBar() {
        final JComboBox<String> testingAs = new JComboBox<>();
        for (String[] user : TEST_USERS) {
            testingAs.addItem(user[1]);
        }
        final JLabel badge = new JLabel("@" + session.getUsername());
        badge.setBorder(new FlatLineBorder(new Insets(4, 10, 4, 10), TestUi.LINE, 1f, 12));
        testingAs.addActionListener(e ->
                session.setUsername(TEST_USERS[testingAs.getSelectedIndex()][0]));
        session.addListener(() -> {
            badge.setText("@" + session.getUsername());
            if (currentView() == DetailsViewName.EDIT_TRUCK && !session.ownsSelectedTruck()) {
                navigate(DetailsViewName.TRUCK_OVERVIEW);
            }
        });

        testingAs.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        testingAs.setToolTipText("Stands in for Log in, which is a teammate's use case");
        // A row that never wraps, so the @user badge always stays visible
        final JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 4, 12));
        bar.add(TestUi.row(8, TestUi.muted("Testing as"), testingAs, badge),
                BorderLayout.EAST);
        return bar;
    }

    private JPanel buildDualPane(JPanel mapView, JPanel details) {
        final JPanel dualPane = new JPanel(new GridBagLayout());
        final GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1.0;
        c.gridx = 0;
        c.weightx = MAP_VIEW_SIZE;
        dualPane.add(mapView, c);
        c.gridx = 1;
        c.weightx = 1 - MAP_VIEW_SIZE;
        dualPane.add(details, c);
        mapView.setPreferredSize(new Dimension(0, 0));
        details.setPreferredSize(new Dimension(0, 0));
        return dualPane;
    }

    // Navigation

    /** Selects a truck (or none) the same way clicking its pin does. */
    private void selectTruck(String truckId) {
        mapViewModel.getState().setSelectedTruckId(truckId);
        mapViewModel.notifySelectionChanged();
    }

    private void onTruckSelected(String truckId) {
        session.setSelectedTruckId(truckId);
        if (truckId == null) {
            navigate(DetailsViewName.TRUCK_LIST);
        } else if (currentView() == DetailsViewName.TRUCK_LIST
                || currentView() == DetailsViewName.EDIT_TRUCK) {
            navigate(DetailsViewName.TRUCK_OVERVIEW);
        } else {
            currentCard().refresh();
        }
    }

    private void navigate(DetailsViewName name) {
        cards.get(name).refresh();
        detailsViewModel.getState().setCurrentViewName(name);
        detailsViewModel.notifyStateChanged();
    }

    private DetailsViewName currentView() {
        return detailsViewModel.getState().getCurrentViewName();
    }

    private TestCards.Card currentCard() {
        return cards.getOrDefault(currentView(), cards.get(DetailsViewName.TRUCK_LIST));
    }

    // Sample data

    private void seedTestData() {
        session.dataAccess.addUser(new User("alice", UserType.REVIEWER));
        session.dataAccess.addUser(new User("bob", UserType.REVIEWER));
        session.dataAccess.addUser(new User("olivia", UserType.OWNER));
        session.dataAccess.addUser(new User("noah", UserType.OWNER));

        // Same trucks as Ethan's map, read from his locations.csv
        List<TruckMapInfo> trucks;
        try {
            trucks = truckFile.getAllTruckMapInfo();
        } catch (RuntimeException exception) {
            trucks = List.of(new TruckMapInfo("a1", "The Blue Truck", 43.66063, -79.39705));
        }
        final String[] cuisines = {"Korean", "Bengali", "Middle Eastern", "Burgers", "Chinese",
            "Fusion"};
        for (int i = 0; i < trucks.size(); i++) {
            final TruckMapInfo info = trucks.get(i);
            final String owner = "a1".equals(info.id()) ? "olivia" : null;
            session.dataAccess.addTruck(new FoodTruck(info.name(),
                    new Location(info.latitude(), info.longitude()),
                    List.of(cuisines[i % cuisines.length]), List.of()), owner);
            session.truckNameById.put(info.id(), info.name());
            if (owner != null) {
                session.ownerByTruckName.put(info.name(), owner);
            }
        }

        final FoodTruck blue = session.dataAccess.getTruck(session.truckNameById.get("a1"));
        blue.addItem(new MenuItem("Popcorn chicken (S)", "", new BigDecimal("5.00")));
        blue.addItem(new MenuItem("Popcorn chicken (M)", "", new BigDecimal("7.00")));
        blue.addItem(new MenuItem("Popcorn chicken (L)", "", new BigDecimal("9.00")));

        // The two sample reviews from the mockup
        final Map<Category, Integer> bobRatings = new EnumMap<>(Category.class);
        bobRatings.put(Category.OVERALL, 5);
        bobRatings.put(Category.SERVICE, 4);
        bobRatings.put(Category.FOOD_QUALITY, 5);
        bobRatings.put(Category.VALUE_FOR_MONEY, 4);
        final List<Image> photos = List.of(samplePhoto(new Color(232, 140, 60)),
                samplePhoto(new Color(96, 165, 96)));
        blue.addReview(Review.fromInApp(new User("bob", UserType.REVIEWER), bobRatings,
                "I really enjoyed the food here!", photos, LocalDateTime.now().minusWeeks(3)));
        blue.addReview(Review.fromGoogleMaps("Karen", Map.of(Category.OVERALL, 1),
                "hate this place, never going again", null, LocalDateTime.now().minusDays(35)));
    }

    private static BufferedImage samplePhoto(Color color) {
        final BufferedImage image = new BufferedImage(160, 120, BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = image.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, 160, 120);
        g.setColor(new Color(255, 255, 255, 210));
        g.fillOval(45, 25, 70, 70);
        g.dispose();
        return image;
    }

    private static Path createImageFolder() {
        try {
            return Files.createTempDirectory("review-test-images");
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create a temporary image folder", exception);
        }
    }
}
