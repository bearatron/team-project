package interface_adapter.add_menu_item;

/**
 * Listens for changes to the AddMenuItemViewModel's state.
 */
public interface AddMenuItemViewModelListener {

    /**
     * Called when the view model's state has changed.
     */
    void stateChanged();
}