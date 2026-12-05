package interface_adapter.update_truck_location;

import interface_adapter.map.MapState;
import interface_adapter.map.MapViewModel;
import interface_adapter.truck_location.TruckLocationState;
import interface_adapter.truck_location.TruckLocationViewModel;
import use_case.map.TruckMapInfo;
import use_case.update_truck_location.UpdateTruckLocationOutputBoundary;
import use_case.update_truck_location.UpdateTruckLocationOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * The Presenter for the Update Truck Location Use Case: shows that the
 * location was saved and moves the truck's pin on the map, or shows an error.
 */
public class UpdateTruckLocationPresenter implements UpdateTruckLocationOutputBoundary {

    /** The message shown after the location is saved. */
    public static final String SUCCESS_MESSAGE = "Saved your location.";

    private final TruckLocationViewModel truckLocationViewModel;
    private final MapViewModel mapViewModel;

    /**
     * Creates a presenter that updates the given view models.
     *
     * @param truckLocationViewModel the truck location view model to update
     * @param mapViewModel the map view model, whose pin for the truck is moved
     */
    public UpdateTruckLocationPresenter(TruckLocationViewModel truckLocationViewModel,
                                        MapViewModel mapViewModel) {
        this.truckLocationViewModel = truckLocationViewModel;
        this.mapViewModel = mapViewModel;
    }

    @Override
    public void prepareSuccessView(UpdateTruckLocationOutputData outputData) {
        final TruckLocationState state = truckLocationViewModel.getState();
        state.markSaved(outputData.getLatitude(), outputData.getLongitude());
        state.setErrorMessage(null);
        state.setSuccessMessage(SUCCESS_MESSAGE);
        truckLocationViewModel.notifyStateChanged();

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
        final TruckLocationState state = truckLocationViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        truckLocationViewModel.notifyStateChanged();
    }
}
