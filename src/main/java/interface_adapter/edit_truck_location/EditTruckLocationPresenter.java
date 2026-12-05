package interface_adapter.edit_truck_location;

import interface_adapter.location_form.LocationFormState;
import interface_adapter.location_form.LocationFormViewModel;
import interface_adapter.map.MapState;
import interface_adapter.map.MapViewModel;
import use_case.edit_truck_location.EditTruckLocationOutputBoundary;
import use_case.edit_truck_location.EditTruckLocationOutputData;
import use_case.map.TruckMapInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * The Presenter for the Edit Truck Location Use Case: shows that the
 * location was saved and moves the truck's pin on the map, or shows an error.
 */
public class EditTruckLocationPresenter implements EditTruckLocationOutputBoundary {

    /** The message shown after the location is saved. */
    public static final String SUCCESS_MESSAGE = "Saved your location.";

    private final LocationFormViewModel locationFormViewModel;
    private final MapViewModel mapViewModel;

    /**
     * Creates a presenter that updates the given view models.
     *
     * @param locationFormViewModel the truck location view model to update
     * @param mapViewModel the map view model, whose pin for the truck is moved
     */
    public EditTruckLocationPresenter(LocationFormViewModel locationFormViewModel,
                                      MapViewModel mapViewModel) {
        this.locationFormViewModel = locationFormViewModel;
        this.mapViewModel = mapViewModel;
    }

    @Override
    public void prepareSuccessView(EditTruckLocationOutputData outputData) {
        final LocationFormState state = locationFormViewModel.getState();
        state.markSaved(outputData.getLatitude(), outputData.getLongitude());
        state.setErrorMessage(null);
        state.setSuccessMessage(SUCCESS_MESSAGE);
        locationFormViewModel.notifyStateChanged();

        final MapState mapState = mapViewModel.getState();
        final List<TruckMapInfo> trucks = new ArrayList<>();
        for (TruckMapInfo truck : mapState.getTrucks()) {
            if (truck.name().equals(outputData.getTruckName())) {
                trucks.add(new TruckMapInfo(truck.name(),
                        outputData.getLatitude(), outputData.getLongitude()));
            } else {
                trucks.add(truck);
            }
        }
        mapState.setTrucks(trucks);
        mapViewModel.notifyStateChanged();
    }

    /**
     * Shows the error and leaves the pin where the owner put it, so they can
     * try saving again.
     *
     * @param errorMessage the explanation of the failure
     */
    @Override
    public void prepareFailView(String errorMessage) {
        final LocationFormState state = locationFormViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        locationFormViewModel.notifyStateChanged();
    }
}
