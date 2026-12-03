package interface_adapter.view_owner_menu;

import interface_adapter.manage_menu.ManageMenuState;
import interface_adapter.manage_menu.ManageMenuViewModel;
import interface_adapter.manage_menu.MenuItemRow;
import use_case.view_owner_menu.ViewOwnerMenuOutputBoundary;
import use_case.view_owner_menu.ViewOwnerMenuOutputData;

import java.util.List;

/**
 * The Presenter for the View Owner Menu Use Case.
 */
public class ViewOwnerMenuPresenter implements ViewOwnerMenuOutputBoundary {

    private final ManageMenuViewModel manageMenuViewModel;

    /**
     * Creates a presenter that updates the given view model.
     *
     * @param manageMenuViewModel the view model to update
     */
    public ViewOwnerMenuPresenter(ManageMenuViewModel manageMenuViewModel) {
        this.manageMenuViewModel = manageMenuViewModel;
    }

    @Override
    public void prepareSuccessView(ViewOwnerMenuOutputData outputData) {
        final List<MenuItemRow> rows = outputData.getItems().stream()
                .map(item -> MenuItemRow.of(item.name(), item.description(), item.price()))
                .toList();

        final ManageMenuState state = manageMenuViewModel.getState();
        state.setItems(rows);
        clearSelection(state);
        state.setErrorMessage(null);
        state.setSuccessMessage(null);
        manageMenuViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ManageMenuState state = manageMenuViewModel.getState();
        state.setItems(List.of());
        clearSelection(state);
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        manageMenuViewModel.notifyStateChanged();
    }

    /**
     * Clears the selected item and the edit form, since a freshly loaded list
     * has nothing selected yet.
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
