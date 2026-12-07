package interface_adapter.owner_truck_status;

import entities.User;
import use_case.owner_truck_status.OwnerTruckStatusInputBoundary;
import use_case.owner_truck_status.OwnerTruckStatusInputData;

/** Submits the current session's account for a truck assignment check. */
public class OwnerTruckStatusController {
    private final OwnerTruckStatusInputBoundary inputBoundary;

    /**
     * Creates the controller.
     *
     * @param inputBoundary the assignment-status use case
     */
    public OwnerTruckStatusController(OwnerTruckStatusInputBoundary inputBoundary) {
        this.inputBoundary = inputBoundary;
    }

    /**
     * Checks the assignment for the current session.
     *
     * @param user the signed-in account, or {@code null} for a guest
     */
    public void execute(User user) {
        inputBoundary.execute(new OwnerTruckStatusInputData(user));
    }
}
