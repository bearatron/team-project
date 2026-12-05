package use_case.view_owner_cuisine;

import entities.FoodTruck;
import entities.PriceRange;

import java.math.BigDecimal;

/**
 * The View Owner Cuisine Interactor.
 */
public class ViewOwnerCuisineInteractor implements ViewOwnerCuisineInputBoundary {
    private final ViewOwnerCuisineDataAccessInterface dataAccessObject;
    private final ViewOwnerCuisineOutputBoundary presenter;

    /**
     * Creates a new interactor for the View Owner Cuisine Use Case.
     *
     * @param dataAccessObject the data access object for food trucks
     * @param presenter the output boundary to send results to
     */
    public ViewOwnerCuisineInteractor(ViewOwnerCuisineDataAccessInterface dataAccessObject,
                                      ViewOwnerCuisineOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewOwnerCuisineInputData viewOwnerCuisineInputData) {
        final FoodTruck truck =
                dataAccessObject.getTruckByOwner(viewOwnerCuisineInputData.getUsername());

        if (truck == null) {
            presenter.prepareFailView("You must be an owner with a registered truck.");
        } else {
            presenter.prepareSuccessView(createOutputData(truck));
        }
    }

    /**
     * Builds the output data from the truck's current details.
     *
     * @param truck the owner's truck
     * @return the truck's cuisines and price range
     */
    private ViewOwnerCuisineOutputData createOutputData(FoodTruck truck) {
        final PriceRange priceRange = truck.getPriceRange();
        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        if (priceRange != null) {
            minPrice = priceRange.getMin();
            maxPrice = priceRange.getMax();
        }
        return new ViewOwnerCuisineOutputData(truck.getCuisineType(), minPrice, maxPrice);
    }
}
