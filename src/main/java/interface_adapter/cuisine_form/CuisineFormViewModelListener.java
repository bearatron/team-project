package interface_adapter.cuisine_form;

/**
 * A listener that is notified when the Cuisine Form View Model's state changes.
 */
public interface CuisineFormViewModelListener {

    /**
     * Called after the state has changed, so the listener can refresh itself.
     */
    void stateChanged();
}
