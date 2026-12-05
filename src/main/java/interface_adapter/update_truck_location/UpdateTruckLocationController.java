package interface_adapter.update_truck_location;

import use_case.update_truck_location.UpdateTruckLocationInputBoundary;
import use_case.update_truck_location.UpdateTruckLocationInputData;

/**
 * The Controller for the Update Truck Location Use Case.
 */
public class UpdateTruckLocationController {

    private final UpdateTruckLocationInputBoundary updateTruckLocationInteractor;

    /**
     * Creates a controller that sends requests to the given use case.
     *
     * @param updateTruckLocationInteractor the use case to call
     */
    public UpdateTruckLocationController(
            UpdateTruckLocationInputBoundary updateTruckLocationInteractor) {
        this.updateTruckLocationInteractor = updateTruckLocationInteractor;
    }

    /**
     * Executes the Update Truck Location Use Case.
     *
     * @param username the username of the logged-in owner
     * @param latitude the new latitude
     * @param longitude the new longitude
     */
    public void execute(String username, double latitude, double longitude) {
        updateTruckLocationInteractor.execute(
                new UpdateTruckLocationInputData(username, latitude, longitude));
    }
}
