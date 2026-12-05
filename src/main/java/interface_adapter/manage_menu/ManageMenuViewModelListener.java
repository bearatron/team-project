package interface_adapter.manage_menu;

/**
 * A listener that is notified when the Manage Menu View Model's state changes.
 */
public interface ManageMenuViewModelListener {

    /**
     * Called after the state has changed, so the listener can refresh itself.
     */
    void stateChanged();
}
