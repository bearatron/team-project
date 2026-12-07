package use_case.edit_truck_location;

/**
 * The output boundary for the Edit Truck Location Use Case.
 */
public interface EditTruckLocationOutputBoundary {

    /**
     * Prepares the success view for the Edit Truck Location Use Case.
     *
     * @param outputData the truck and its saved location
     */
    void prepareSuccessView(EditTruckLocationOutputData outputData);

    /**
     * Prepares the failure view for the Edit Truck Location Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
