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

    /**
     * Creates a new AppBuilder.
     */
    public AppBuilder() {
        cardPanel.setLayout(cardLayout);

        // Temporary sample data until trucks can be registered through signup
        foodTruckDataAccessObject.addTruck(DEMO_OWNER, new FoodTruck("Food Truck 1",
                new Location(43.66, -79.39), List.of("Korean"), List.of()));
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