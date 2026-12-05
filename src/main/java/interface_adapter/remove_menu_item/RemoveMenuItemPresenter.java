package interface_adapter.remove_menu_item;

import interface_adapter.manage_menu.ManageMenuState;
import interface_adapter.manage_menu.ManageMenuViewModel;
import use_case.remove_menu_item.RemoveMenuItemOutputBoundary;
import use_case.remove_menu_item.RemoveMenuItemOutputData;

/**
 * The Presenter for the Remove Menu Item Use Case: removes the item from the
 * owner's menu list, or shows why it could not be removed.
 */
public class RemoveMenuItemPresenter implements RemoveMenuItemOutputBoundary {

    private final ManageMenuViewModel manageMenuViewModel;

    /**
     * Creates a presenter that updates the given view model.
     *
     * @param manageMenuViewModel the view model to update
     */
    public RemoveMenuItemPresenter(ManageMenuViewModel manageMenuViewModel) {
        this.manageMenuViewModel = manageMenuViewModel;
    }

    @Override
    public void prepareSuccessView(RemoveMenuItemOutputData outputData) {
        final ManageMenuState state = manageMenuViewModel.getState();
        state.removeItem(outputData.getName());
        clearSelection(state);
        state.setErrorMessage(null);
        state.setSuccessMessage("Removed \"" + outputData.getName() + "\" from your menu.");
        manageMenuViewModel.notifyStateChanged();
    }

    /**
     * Shows the error and keeps the item selected, so the owner can see which
     * item could not be removed.
     *
     * @param errorMessage the explanation of the failure
     */
    @Override
    public void prepareFailView(String errorMessage) {
        final ManageMenuState state = manageMenuViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        manageMenuViewModel.notifyStateChanged();
    }

    /**
     * Clears the selected item and the edit form, since the removed item can
     * no longer be edited.
     *
     * @param state the state to update
     */
    private void clearSelection(ManageMenuState state) {
        state.setSelectedName(null);
        state.setName("");
        state.setPrice("");
        state.setDescription("");
    }
}
