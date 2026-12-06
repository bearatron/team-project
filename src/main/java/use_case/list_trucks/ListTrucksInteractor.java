package use_case.list_trucks;

import entities.Category;
import entities.FoodTruck;
import entities.PriceRange;
import use_case.CategoryRating;
import use_case.RatingAggregator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The List Trucks Interactor.
 */
public class ListTrucksInteractor implements ListTrucksInputBoundary {
    /** Shown when the trucks cannot be loaded. */
    public static final String LOAD_FAILED_MESSAGE = "Couldn't load trucks.";

    private final ListTrucksDataAccessInterface dataAccessObject;
    private final ListTrucksOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccessObject the DAO used to load the trucks
     * @param presenter the presenter that receives the result
     */
    public ListTrucksInteractor(ListTrucksDataAccessInterface dataAccessObject,
                                ListTrucksOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        final List<FoodTruck> trucks;
        try {
            trucks = dataAccessObject.getAllTrucks();
        } catch (RuntimeException ex) {
            presenter.prepareFailView(LOAD_FAILED_MESSAGE);
            return;
        }

        final List<TruckSummary> summaries = new ArrayList<>();
        for (FoodTruck truck : trucks) {
            // a truck without a location has no pin, so it is left off the list too
            if (truck.getLocation() != null) {
                summaries.add(summarize(truck));
            }
        }
        summaries.sort(Comparator.comparing(TruckSummary::name, String.CASE_INSENSITIVE_ORDER));
        presenter.prepareSuccessView(new ListTrucksOutputData(summaries));
    }

    /**
     * Builds the list entry for one truck.
     *
     * @param truck the truck
     * @return the truck's summary
     */
    private TruckSummary summarize(FoodTruck truck) {
        final PriceRange priceRange = truck.getPriceRange();
        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        if (priceRange != null) {
            minPrice = priceRange.getMin();
            maxPrice = priceRange.getMax();
        }
        final CategoryRating overall = RatingAggregator.aggregate(truck.getReviews(), Category.OVERALL);
        return new TruckSummary(truck.getName(), truck.getCuisineType(), minPrice, maxPrice,
                overall.average(), overall.count());
    }
}
