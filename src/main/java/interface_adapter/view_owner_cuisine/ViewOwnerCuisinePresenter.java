package interface_adapter.view_owner_cuisine;

import interface_adapter.cuisine_form.CuisineFormState;
import interface_adapter.cuisine_form.CuisineFormViewModel;
import interface_adapter.cuisine_form.PriceRangeText;
import use_case.view_owner_cuisine.ViewOwnerCuisineOutputBoundary;
import use_case.view_owner_cuisine.ViewOwnerCuisineOutputData;

/**
 * The Presenter for the View Owner Cuisine Use Case: fills the cuisine form
 * with the truck's current cuisines and price range.
 */
public class ViewOwnerCuisinePresenter implements ViewOwnerCuisineOutputBoundary {

    /** Placed between cuisines in the text field, matching how owners type them. */
    private static final String CUISINE_SEPARATOR = ", ";

    private final CuisineFormViewModel cuisineFormViewModel;

    /**
     * Creates a presenter that updates the given view model.
     *
     * @param cuisineFormViewModel the view model to update
     */
    public ViewOwnerCuisinePresenter(CuisineFormViewModel cuisineFormViewModel) {
        this.cuisineFormViewModel = cuisineFormViewModel;
    }

    @Override
    public void prepareSuccessView(ViewOwnerCuisineOutputData outputData) {
        final CuisineFormState state = cuisineFormViewModel.getState();
        state.setCuisineText(String.join(CUISINE_SEPARATOR, outputData.getCuisines()));
        state.setPriceRangeText(
                PriceRangeText.format(outputData.getMinPrice(), outputData.getMaxPrice()));
        state.setErrorMessage(null);
        state.setSuccessMessage(null);
        cuisineFormViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final CuisineFormState state = cuisineFormViewModel.getState();
        state.setCuisineText("");
        state.setPriceRangeText("");
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        cuisineFormViewModel.notifyStateChanged();
    }
}
