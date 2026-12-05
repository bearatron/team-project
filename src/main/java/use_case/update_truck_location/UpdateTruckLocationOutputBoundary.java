package use_case.update_truck_location;

/**
 * The output boundary for the Update Truck Location Use Case.
 */
public interface UpdateTruckLocationOutputBoundary {

    /**
     * Prepares the success view for the Update Truck Location Use Case.
     *
     * @param outputData the truck and its saved location
     */
    void prepareSuccessView(UpdateTruckLocationOutputData outputData);

    /**
     * Prepares the failure view for the Update Truck Location Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
