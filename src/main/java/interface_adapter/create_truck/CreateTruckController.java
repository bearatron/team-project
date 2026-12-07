package interface_adapter.create_truck;

import use_case.create_truck.CreateTruckInputBoundary;
import use_case.create_truck.CreateTruckInputData;

/** Passes the truck form submission into the create-truck use case. */
public class CreateTruckController {
    private final CreateTruckInputBoundary inputBoundary;

    /**
     * Creates the controller.
     *
     * @param inputBoundary the truck creation use case
     */
    public CreateTruckController(CreateTruckInputBoundary inputBoundary) {
        this.inputBoundary = inputBoundary;
    }

    /**
     * Submits a truck name.
     *
     * @param truckName the name entered by the owner
     */
    public void execute(String truckName) {
        inputBoundary.execute(new CreateTruckInputData(truckName));
    }
}
