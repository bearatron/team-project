package use_case.edit_cuisine;

import entities.FoodTruck;
import entities.PriceRange;
import use_case.CuisineInputValidator;
import use_case.SaveFailure;

import java.math.BigDecimal;
import java.util.List;

/**
 * The Edit Cuisine Interactor.
 */
public class EditCuisineInteractor implements EditCuisineInputBoundary {
    private final EditCuisineDataAccessInterface dataAccessObject;
    private final EditCuisineOutputBoundary presenter;

    /**
     * Creates a new interactor for the Edit Cuisine Use Case.
     *
     * @param dataAccessObject the data access object for food trucks
     * @param presenter the output boundary to send results to
     */
    public EditCuisineInteractor(EditCuisineDataAccessInterface dataAccessObject,
                                 EditCuisineOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(EditCuisineInputData editCuisineInputData) {
        final FoodTruck truck =
                dataAccessObject.getTruckByOwner(editCuisineInputData.getUsername());
        final List<String> cuisines =
                CuisineInputValidator.parseCuisines(editCuisineInputData.getCuisineText());
        final String error = CuisineInputValidator.findError(cuisines);

        if (truck == null) {
            presenter.prepareFailView("You must be an owner with a registered truck.");
        } else if (error != null) {
            presenter.prepareFailView(error);
        } else {
            truck.updateCuisineType(cuisines);
            try {
                dataAccessObject.save(truck);
            } catch (RuntimeException exception) {
                presenter.prepareFailView(SaveFailure.MESSAGE);
                return;
            }
            presenter.prepareSuccessView(createOutputData(truck));
        }
    }

    /**
     * Builds the output data from the truck's details after the edit.
     *
     * @param truck the owner's truck, already updated
     * @return the truck's cuisines and price range
     */
    private EditCuisineOutputData createOutputData(FoodTruck truck) {
        final PriceRange priceRange = truck.getPriceRange();
        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        if (priceRange != null) {
            minPrice = priceRange.getMin();
            maxPrice = priceRange.getMax();
        }
        return new EditCuisineOutputData(truck.getCuisineType(), minPrice, maxPrice);
    }
}
