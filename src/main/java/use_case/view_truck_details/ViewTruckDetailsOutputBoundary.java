package use_case.view_truck_details;

/**
 * The Output Boundary for the View Truck Details Use Case.
 */
public interface ViewTruckDetailsOutputBoundary {

    /**
     * Prepares the success view for the View Truck Details Use Case.
     *
     * @param outputData the truck's details
     */
    void prepareSuccessView(ViewTruckDetailsOutputData outputData);

    /**
     * Prepares the failure view for the View Truck Details Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
