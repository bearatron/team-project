package interface_adapter.remove_menu_item;

import use_case.remove_menu_item.RemoveMenuItemOutputBoundary;
import use_case.remove_menu_item.RemoveMenuItemOutputData;

/**
 * The Presenter for the Remove Menu Item Use Case.
 */
public class RemoveMenuItemPresenter implements RemoveMenuItemOutputBoundary {

    private final RemoveMenuItemViewModel removeMenuItemViewModel;

    /**
     * Creates a presenter that updates the given view model.
     *
     * @param removeMenuItemViewModel the view model to update
     */
    public RemoveMenuItemPresenter(RemoveMenuItemViewModel removeMenuItemViewModel) {
        this.removeMenuItemViewModel = removeMenuItemViewModel;
    }

    @Override
    public void prepareSuccessView(RemoveMenuItemOutputData outputData) {
        final RemoveMenuItemState state = removeMenuItemViewModel.getState();
        state.setSuccessMessage("Removed \"" + outputData.getName() + "\" from your menu.");
        state.setErrorMessage(null);
        state.setName("");
        removeMenuItemViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final RemoveMenuItemState state = removeMenuItemViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        removeMenuItemViewModel.notifyStateChanged();
    }
}
