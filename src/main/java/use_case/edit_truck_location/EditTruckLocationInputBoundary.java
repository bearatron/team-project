package use_case.edit_truck_location;

/**
 * The Input Boundary for the Edit Truck Location Use Case.
 */
public interface EditTruckLocationInputBoundary {

    /**
     * Executes the Edit Truck Location use case.
     *
     * @param inputData the owner and the new coordinates
     */
    void execute(EditTruckLocationInputData inputData);
}
