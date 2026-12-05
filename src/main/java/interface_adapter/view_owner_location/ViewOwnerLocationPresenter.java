package interface_adapter.view_owner_location;

import interface_adapter.location_form.LocationFormState;
import interface_adapter.location_form.LocationFormViewModel;
import interface_adapter.map.MapState;
import interface_adapter.map.MapViewModel;
import use_case.view_owner_location.ViewOwnerLocationOutputBoundary;
import use_case.view_owner_location.ViewOwnerLocationOutputData;

/**
 * The Presenter for the View Owner Location Use Case: starts editing the
 * owner's truck location and selects that truck on the map.
 */
public class ViewOwnerLocationPresenter implements ViewOwnerLocationOutputBoundary {

    private final LocationFormViewModel locationFormViewModel;
    private final MapViewModel mapViewModel;

    /**
     * Creates a presenter that updates the given view models.
     *
     * @param locationFormViewModel the truck location view model to update
     * @param mapViewModel the map view model, used to select the owner's truck
     */
    public ViewOwnerLocationPresenter(LocationFormViewModel locationFormViewModel,
                                      MapViewModel mapViewModel) {
        this.locationFormViewModel = locationFormViewModel;
        this.mapViewModel = mapViewModel;
    }

    @Override
    public void prepareSuccessView(ViewOwnerLocationOutputData outputData) {
        final LocationFormState state = locationFormViewModel.getState();
        state.startEditing(outputData.getTruckName(),
                outputData.getLatitude(), outputData.getLongitude());
        locationFormViewModel.notifyStateChanged();

        final MapState mapState = mapViewModel.getState();
        mapState.setSelectedTruckName(outputData.getTruckName());
        mapViewModel.notifySelectionChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final LocationFormState state = locationFormViewModel.getState();
        state.stopEditing();
        state.setErrorMessage(errorMessage);
        locationFormViewModel.notifyStateChanged();
    }
}
