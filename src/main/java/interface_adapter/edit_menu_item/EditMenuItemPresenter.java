package interface_adapter.edit_menu_item;

import interface_adapter.manage_menu.ManageMenuState;
import interface_adapter.manage_menu.ManageMenuViewModel;
import interface_adapter.manage_menu.MenuItemRow;
import use_case.edit_menu_item.EditMenuItemOutputBoundary;
import use_case.edit_menu_item.EditMenuItemOutputData;

/**
 * The Presenter for the Edit Menu Item Use Case.
 */
public class EditMenuItemPresenter implements EditMenuItemOutputBoundary {

    private final ManageMenuViewModel manageMenuViewModel;

    /**
     * Creates a presenter that updates the given view model.
     *
     * @param manageMenuViewModel the view model to update
     */
    public EditMenuItemPresenter(ManageMenuViewModel manageMenuViewModel) {
        this.manageMenuViewModel = manageMenuViewModel;
    }

    @Override
    public void prepareSuccessView(EditMenuItemOutputData outputData) {
        final MenuItemRow updatedRow = MenuItemRow.of(
                outputData.getNewName(), outputData.getDescription(), outputData.getPrice());

        final ManageMenuState state = manageMenuViewModel.getState();
        state.replaceItem(outputData.getOriginalName(), updatedRow);
        state.selectItem(updatedRow);
        state.setSuccessMessage("Saved changes to \"" + outputData.getNewName() + "\".");
        manageMenuViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ManageMenuState state = manageMenuViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        manageMenuViewModel.notifyStateChanged();
    }
}
