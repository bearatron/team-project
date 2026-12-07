package use_case.owner_truck_status;

/** Loads truck assignment status for the current account. */
public interface OwnerTruckStatusInputBoundary {
    /**
     * Checks the signed-in account's assignment.
     *
     * @param inputData the account whose status is requested
     */
    void execute(OwnerTruckStatusInputData inputData);
}
