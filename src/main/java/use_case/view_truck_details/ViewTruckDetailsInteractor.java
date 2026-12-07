package use_case.view_truck_details;

import entities.Category;
import entities.FoodTruck;
import entities.MenuItem;
import entities.PriceRange;
import use_case.RatingAggregator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * The View Truck Details Interactor.
 */
public class ViewTruckDetailsInteractor implements ViewTruckDetailsInputBoundary {
    /** Shown when no truck has the requested name. */
    public static final String NOT_FOUND_MESSAGE = "This truck no longer exists.";

    /** Shown when the truck cannot be loaded. */
    public static final String LOAD_FAILED_MESSAGE = "Couldn't load this truck.";

    private final ViewTruckDetailsDataAccessInterface dataAccessObject;
    private final ViewTruckDetailsOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccessObject the DAO used to load the truck
     * @param presenter the presenter that receives the result
     */
    public ViewTruckDetailsInteractor(ViewTruckDetailsDataAccessInterface dataAccessObject,
                                      ViewTruckDetailsOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewTruckDetailsInputData inputData) {
        final FoodTruck truck;
        try {
            truck = dataAccessObject.getTruck(inputData.getTruckName());
        } catch (RuntimeException ex) {
            presenter.prepareFailView(LOAD_FAILED_MESSAGE);
            return;
        }

        if (truck == null) {
            presenter.prepareFailView(NOT_FOUND_MESSAGE);
        } else {
            presenter.prepareSuccessView(createOutputData(truck));
        }
    }

    /**
     * Builds the output data from the truck.
     *
     * @param truck the truck to show
     * @return the truck's details
     */
    private ViewTruckDetailsOutputData createOutputData(FoodTruck truck) {
        final PriceRange priceRange = truck.getPriceRange();
        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        if (priceRange != null) {
            minPrice = priceRange.getMin();
            maxPrice = priceRange.getMax();
        }

        final List<TruckMenuItem> menu = new ArrayList<>();
        for (MenuItem item : truck.getMenu()) {
            menu.add(new TruckMenuItem(item.getName(), item.getDescription(), item.getPrice()));
        }

        return new ViewTruckDetailsOutputData(truck.getName(), truck.getCuisineType(),
                minPrice, maxPrice, menu,
                RatingAggregator.aggregate(truck.getReviews(), Category.OVERALL),
                RatingAggregator.aggregate(truck.getReviews()));
    }
}
