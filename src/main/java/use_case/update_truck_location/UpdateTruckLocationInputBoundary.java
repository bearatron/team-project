package use_case.update_truck_location;

/**
 * The Input Boundary for the Update Truck Location Use Case.
 */
public interface UpdateTruckLocationInputBoundary {

    /**
     * Executes the Update Truck Location use case.
     *
     * @param inputData the owner and the new coordinates
     */
    void execute(UpdateTruckLocationInputData inputData);
}
