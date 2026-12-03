package interface_adapter.map;

import use_case.map.MapOutputBoundary;
import use_case.map.MapOutputData;

/**
 * The Presenter for the Map Use Case.
 */
public class MapPresenter implements MapOutputBoundary {
    private final MapViewModel mapViewModel;

    /**
     * Creates the presenter.
     *
     * @param mapViewModel the view model to update
     */
    public MapPresenter(MapViewModel mapViewModel) {
        this.mapViewModel = mapViewModel;
    }

    @Override
    public void prepareSuccessView(MapOutputData outputData) {
        final MapState state = mapViewModel.getState();
        state.setTrucks(outputData.getTrucks());
        state.setError(null);
        mapViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final MapState state = mapViewModel.getState();
        state.setError(errorMessage);
        mapViewModel.notifyStateChanged();
    }
}
