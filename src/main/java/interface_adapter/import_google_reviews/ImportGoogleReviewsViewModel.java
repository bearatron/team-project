package interface_adapter.import_google_reviews;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model for the Import Google Maps Reviews view.
 */
public class ImportGoogleReviewsViewModel {
    public static final String VIEW_NAME = "import google reviews";

    private final List<ImportGoogleReviewsViewModelListener> listeners = new ArrayList<>();
    private ImportGoogleReviewsState state = new ImportGoogleReviewsState();

    public ImportGoogleReviewsState getState() {
        return state;
    }

    public void setState(ImportGoogleReviewsState state) {
        this.state = state;
    }

    /**
     * Registers a listener (the view) to be told about state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(ImportGoogleReviewsViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state has changed.
     */
    public void notifyStateChanged() {
        for (ImportGoogleReviewsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
