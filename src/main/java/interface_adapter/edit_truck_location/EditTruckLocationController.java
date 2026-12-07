package interface_adapter.edit_truck_location;

import use_case.edit_truck_location.EditTruckLocationInputBoundary;
import use_case.edit_truck_location.EditTruckLocationInputData;

/**
 * The Controller for the Edit Truck Location Use Case.
 */
public class EditTruckLocationController {

    private final EditTruckLocationInputBoundary editTruckLocationInteractor;

    /**
     * Creates a controller that sends requests to the given use case.
     *
     * @param editTruckLocationInteractor the use case to call
     */
    public EditTruckLocationController(
            EditTruckLocationInputBoundary editTruckLocationInteractor) {
        this.editTruckLocationInteractor = editTruckLocationInteractor;
    }

    /**
     * Executes the Edit Truck Location Use Case.
     *
     * @param username the username of the logged-in owner
     * @param latitude the new latitude
     * @param longitude the new longitude
     */
    public void execute(String username, double latitude, double longitude) {
        editTruckLocationInteractor.execute(
                new EditTruckLocationInputData(username, latitude, longitude));
    }
}
