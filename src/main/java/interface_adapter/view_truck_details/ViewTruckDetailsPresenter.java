package interface_adapter.view_truck_details;

import interface_adapter.PriceText;
import interface_adapter.RatingText;
import interface_adapter.truck_details.MenuRow;
import interface_adapter.truck_details.RatingRow;
import interface_adapter.truck_details.TruckDetailsState;
import interface_adapter.truck_details.TruckDetailsViewModel;
import use_case.CategoryRating;
import use_case.view_truck_details.TruckMenuItem;
import use_case.view_truck_details.ViewTruckDetailsOutputBoundary;
import use_case.view_truck_details.ViewTruckDetailsOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * The Presenter for the View Truck Details Use Case: turns the truck's details into
 * the text on its page.
 */
public class ViewTruckDetailsPresenter implements ViewTruckDetailsOutputBoundary {

    private static final String CUISINE_SEPARATOR = ", ";

    private final TruckDetailsViewModel truckDetailsViewModel;

    /**
     * Creates a presenter that updates the given view model.
     *
     * @param truckDetailsViewModel the view model to update
     */
    public ViewTruckDetailsPresenter(TruckDetailsViewModel truckDetailsViewModel) {
        this.truckDetailsViewModel = truckDetailsViewModel;
    }

    @Override
    public void prepareSuccessView(ViewTruckDetailsOutputData outputData) {
        final List<RatingRow> ratingRows = new ArrayList<>();
        for (CategoryRating rating : outputData.getRatings()) {
            ratingRows.add(new RatingRow(RatingText.categoryLabel(rating.category()),
                    RatingText.category(rating.average(), rating.count())));
        }

        final List<MenuRow> menuRows = new ArrayList<>();
        for (TruckMenuItem item : outputData.getMenu()) {
            final String description = item.description() == null ? "" : item.description();
            menuRows.add(new MenuRow(item.name(), PriceText.format(item.price()), description));
        }

        final CategoryRating overall = outputData.getOverallRating();

        final TruckDetailsState state = truckDetailsViewModel.getState();
        state.setName(outputData.getName());
        state.setRatingText(RatingText.overall(overall.average(), overall.count()));
        state.setCuisineText(String.join(CUISINE_SEPARATOR, outputData.getCuisines()));
        state.setPriceText(PriceText.range(outputData.getMinPrice(), outputData.getMaxPrice()));
        state.setRatingRows(ratingRows);
        state.setMenuRows(menuRows);
        state.setErrorMessage(null);
        truckDetailsViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final TruckDetailsState state = truckDetailsViewModel.getState();
        state.setName("");
        state.setRatingText("");
        state.setCuisineText("");
        state.setPriceText("");
        state.setRatingRows(List.of());
        state.setMenuRows(List.of());
        state.setErrorMessage(errorMessage);
        truckDetailsViewModel.notifyStateChanged();
    }
}
