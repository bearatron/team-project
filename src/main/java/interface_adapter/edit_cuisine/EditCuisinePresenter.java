package interface_adapter.edit_cuisine;

import interface_adapter.cuisine_form.CuisineFormState;
import interface_adapter.cuisine_form.CuisineFormViewModel;
import interface_adapter.cuisine_form.PriceRangeText;
import use_case.edit_cuisine.EditCuisineOutputBoundary;
import use_case.edit_cuisine.EditCuisineOutputData;

/**
 * The Presenter for the Edit Cuisine Use Case: shows the saved cuisines and a
 * success message, or an error message if the cuisines could not be saved.
 */
public class EditCuisinePresenter implements EditCuisineOutputBoundary {

    /** The message shown after the cuisines are saved. */
    public static final String SUCCESS_MESSAGE = "Saved your cuisines.";

    /** Placed between cuisines in the text field, matching how owners type them. */
    private static final String CUISINE_SEPARATOR = ", ";

    private final CuisineFormViewModel cuisineFormViewModel;

    /**
     * Creates a presenter that updates the given view model.
     *
     * @param cuisineFormViewModel the view model to update
     */
    public EditCuisinePresenter(CuisineFormViewModel cuisineFormViewModel) {
        this.cuisineFormViewModel = cuisineFormViewModel;
    }

    @Override
    public void prepareSuccessView(EditCuisineOutputData outputData) {
        final CuisineFormState state = cuisineFormViewModel.getState();
        state.setCuisineText(String.join(CUISINE_SEPARATOR, outputData.getCuisines()));
        state.setPriceRangeText(
                PriceRangeText.format(outputData.getMinPrice(), outputData.getMaxPrice()));
        state.setErrorMessage(null);
        state.setSuccessMessage(SUCCESS_MESSAGE);
        cuisineFormViewModel.notifyStateChanged();
    }

    /**
     * Shows the error and leaves the cuisine field as the owner typed it, so
     * they can fix it instead of typing it again.
     *
     * @param errorMessage the explanation of the failure
     */
    @Override
    public void prepareFailView(String errorMessage) {
        final CuisineFormState state = cuisineFormViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        cuisineFormViewModel.notifyStateChanged();
    }
}
