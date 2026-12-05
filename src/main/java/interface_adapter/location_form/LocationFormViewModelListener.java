package interface_adapter.location_form;

/**
 * Listens for changes to the Location Form View Model's state.
 * Implemented by LocationFormFormView; MapView registers a lambda.
 */
public interface LocationFormViewModelListener {

    /**
     * The location form state (editing, pin position or messages) changed.
     */
    void stateChanged();
}
