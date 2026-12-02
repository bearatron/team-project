package app;

import data_access.InMemoryFoodTruckDataAccessObject;
import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import interface_adapter.add_menu_item.AddMenuItemController;
import interface_adapter.add_menu_item.AddMenuItemPresenter;
import interface_adapter.add_menu_item.AddMenuItemViewModel;
import interface_adapter.remove_menu_item.RemoveMenuItemController;
import interface_adapter.remove_menu_item.RemoveMenuItemPresenter;
import interface_adapter.remove_menu_item.RemoveMenuItemViewModel;
import java.awt.CardLayout;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import use_case.add_menu_item.AddMenuItemInputBoundary;
import use_case.add_menu_item.AddMenuItemInteractor;
import use_case.add_menu_item.AddMenuItemOutputBoundary;
import use_case.remove_menu_item.RemoveMenuItemInputBoundary;
import use_case.remove_menu_item.RemoveMenuItemInteractor;
import use_case.remove_menu_item.RemoveMenuItemOutputBoundary;
import view.AddMenuItemView;
import view.RemoveMenuItemView;

/**
 * Builds the application by creating each view and use case and connecting them.
 */
public class AppBuilder {
    // Temporary until signup/login exist: every action runs as this owner
    private static final String DEMO_OWNER = "owner";

    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    private final InMemoryFoodTruckDataAccessObject foodTruckDataAccessObject =
            new InMemoryFoodTruckDataAccessObject();

    private AddMenuItemViewModel addMenuItemViewModel;
    private AddMenuItemView addMenuItemView;

    private RemoveMenuItemViewModel removeMenuItemViewModel;
    private RemoveMenuItemView removeMenuItemView;

    /**
     * Creates a new AppBuilder.
     */
    public AppBuilder() {
        cardPanel.setLayout(cardLayout);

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
        cardPanel.add(removeMenuItemView, RemoveMenuItemViewModel.VIEW_NAME);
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
     * Builds the application window.
     *
     * @return the application frame
     */
    public JFrame build() {
        final JFrame application = new JFrame("Food Truck App");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(cardPanel);
        cardLayout.show(cardPanel, AddMenuItemViewModel.VIEW_NAME);
        return application;
    }
}