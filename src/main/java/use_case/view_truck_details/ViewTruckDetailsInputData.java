package use_case.view_truck_details;

/**
 * The Input Data for the View Truck Details Use Case.
 */
public class ViewTruckDetailsInputData {

    private final String truckName;

    /**
     * Creates the input data.
     *
     * @param truckName the name of the truck to show
     */
    public ViewTruckDetailsInputData(String truckName) {
        this.truckName = truckName;
    }

    String getTruckName() {
        return truckName;
    }
}
