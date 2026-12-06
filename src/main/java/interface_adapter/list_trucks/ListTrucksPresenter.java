package interface_adapter.list_trucks;

import interface_adapter.PriceText;
import interface_adapter.RatingText;
import interface_adapter.truck_list.TruckCardRow;
import interface_adapter.truck_list.TruckListState;
import interface_adapter.truck_list.TruckListViewModel;
import use_case.list_trucks.ListTrucksOutputBoundary;
import use_case.list_trucks.ListTrucksOutputData;
import use_case.list_trucks.TruckSummary;

import java.util.ArrayList;
import java.util.List;

/**
 * The Presenter for the List Trucks Use Case: turns each truck into the text on its card.
 */
public class ListTrucksPresenter implements ListTrucksOutputBoundary {

    /** The most cuisines shown on a card before the rest are counted as "+N". */
    static final int MAX_CUISINES_SHOWN = 2;

    private static final String CUISINE_SEPARATOR = ", ";

    private final TruckListViewModel truckListViewModel;

    /**
     * Creates a presenter that updates the given view model.
     *
     * @param truckListViewModel the view model to update
     */
    public ListTrucksPresenter(TruckListViewModel truckListViewModel) {
        this.truckListViewModel = truckListViewModel;
    }

    @Override
    public void prepareSuccessView(ListTrucksOutputData outputData) {
        final List<TruckCardRow> cards = new ArrayList<>();
        for (TruckSummary truck : outputData.getTrucks()) {
            cards.add(new TruckCardRow(
                    truck.name(),
                    RatingText.overall(truck.overallAverage(), truck.reviewCount()),
                    PriceText.range(truck.minPrice(), truck.maxPrice()),
                    shortCuisineText(truck.cuisines()),
                    String.join(CUISINE_SEPARATOR, truck.cuisines())));
        }

        final TruckListState state = truckListViewModel.getState();
        state.setCards(cards);
        state.setErrorMessage(null);
        truckListViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final TruckListState state = truckListViewModel.getState();
        state.setCards(List.of());
        state.setErrorMessage(errorMessage);
        truckListViewModel.notifyStateChanged();
    }

    /**
     * Shortens the cuisines so a card stays one line, for example "Korean, Japanese +2".
     *
     * @param cuisines every cuisine of the truck
     * @return the first few cuisines, plus how many were left out
     */
    static String shortCuisineText(List<String> cuisines) {
        if (cuisines.size() <= MAX_CUISINES_SHOWN) {
            return String.join(CUISINE_SEPARATOR, cuisines);
        }
        final int hidden = cuisines.size() - MAX_CUISINES_SHOWN;
        return String.join(CUISINE_SEPARATOR, cuisines.subList(0, MAX_CUISINES_SHOWN))
                + " +" + hidden;
    }
}
