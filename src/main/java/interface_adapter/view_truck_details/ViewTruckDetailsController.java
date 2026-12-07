package interface_adapter.view_truck_details;

import use_case.view_truck_details.ViewTruckDetailsInputBoundary;
import use_case.view_truck_details.ViewTruckDetailsInputData;

/**
 * The Controller for the View Truck Details Use Case.
 */
public class ViewTruckDetailsController {

    private final ViewTruckDetailsInputBoundary viewTruckDetailsInteractor;

    /**
     * Creates a controller that sends requests to the given use case.
     *
     * @param viewTruckDetailsInteractor the use case to call
     */
    public ViewTruckDetailsController(ViewTruckDetailsInputBoundary viewTruckDetailsInteractor) {
        this.viewTruckDetailsInteractor = viewTruckDetailsInteractor;
    }

    /**
     * Executes the View Truck Details Use Case, which loads a truck's page.
     *
     * @param truckName the name of the truck to show
     */
    public void execute(String truckName) {
        viewTruckDetailsInteractor.execute(new ViewTruckDetailsInputData(truckName));
    }
}
