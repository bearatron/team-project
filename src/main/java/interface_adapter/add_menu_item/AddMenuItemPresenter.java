package interface_adapter.add_menu_item;

import use_case.add_menu_item.AddMenuItemOutputBoundary;
import use_case.add_menu_item.AddMenuItemOutputData;

import java.math.RoundingMode;

/**
 * The presenter for the Add Menu Item use case.
 */
public class AddMenuItemPresenter implements AddMenuItemOutputBoundary {
    /** The number of decimal places shown in a price. */
    private static final int PRICE_DECIMAL_PLACES = 2;

    private final AddMenuItemViewModel viewModel;

    /**
     * Creates a new AddMenuItemPresenter.
     *
     * @param viewModel the Add Menu Item view model
     */
    public AddMenuItemPresenter(AddMenuItemViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(AddMenuItemOutputData outputData) {
        final AddMenuItemState state = viewModel.getState();
        final String priceText = outputData.getPrice()
                .setScale(PRICE_DECIMAL_PLACES, RoundingMode.HALF_UP).toPlainString();
        state.setSuccessMessage("Added " + outputData.getName() + " ($" + priceText + ")");
        state.setErrorMessage(null);
        state.setName("");
        state.setPrice("");
        state.setDescription("");
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final AddMenuItemState state = viewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}