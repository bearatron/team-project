package interface_adapter.view_owner_location;

import interface_adapter.map.MapState;
import interface_adapter.map.MapViewModel;
import interface_adapter.truck_location.TruckLocationState;
import interface_adapter.truck_location.TruckLocationViewModel;
import use_case.view_owner_location.ViewOwnerLocationOutputBoundary;
import use_case.view_owner_location.ViewOwnerLocationOutputData;

/**
 * The Presenter for the View Owner Location Use Case: starts editing the
 * owner's truck location and selects that truck on the map.
 */
public class ViewOwnerLocationPresenter implements ViewOwnerLocationOutputBoundary {

    private final TruckLocationViewModel truckLocationViewModel;
    private final MapViewModel mapViewModel;

    /**
     * Creates a presenter that updates the given view models.
     *
     * @param truckLocationViewModel the truck location view model to update
     * @param mapViewModel the map view model, used to select the owner's truck
     */
    public ViewOwnerLocationPresenter(TruckLocationViewModel truckLocationViewModel,
                                      MapViewModel mapViewModel) {
        this.truckLocationViewModel = truckLocationViewModel;
        this.mapViewModel = mapViewModel;
    }

    @Override
    public void prepareSuccessView(ViewOwnerLocationOutputData outputData) {
        final TruckLocationState state = truckLocationViewModel.getState();
        state.startEditing(outputData.getTruckName(),
                outputData.getLatitude(), outputData.getLongitude());
        truckLocationViewModel.notifyStateChanged();

        final MapState mapState = mapViewModel.getState();
        mapState.setSelectedTruckName(outputData.getTruckName());
        mapViewModel.notifySelectionChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final TruckLocationState state = truckLocationViewModel.getState();
        state.stopEditing();
        state.setErrorMessage(errorMessage);
        truckLocationViewModel.notifyStateChanged();
    }
}
