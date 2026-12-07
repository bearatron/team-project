package use_case.owner_truck_status;

/** Presents the result of checking an account's truck assignment. */
public interface OwnerTruckStatusOutputBoundary {
    /**
     * Presents the assignment status.
     *
     * @param outputData the status to present
     */
    void present(OwnerTruckStatusOutputData outputData);
}
