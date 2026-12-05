package use_case.update_truck_location;

/**
 * Output Data for the Update Truck Location Use Case: the truck and the
 * location it was saved at.
 */
public class UpdateTruckLocationOutputData {

    private final String truckName;
    private final double latitude;
    private final double longitude;

    /**
     * Creates the output data for a saved location.
     *
     * @param truckName the name of the owner's truck
     * @param latitude the saved latitude
     * @param longitude the saved longitude
     */
    public UpdateTruckLocationOutputData(String truckName, double latitude, double longitude) {
        this.truckName = truckName;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Returns the name of the owner's truck.
     *
     * @return the truck's name
     */
    public String getTruckName() {
        return truckName;
    }

    /**
     * Returns the saved latitude.
     *
     * @return the latitude
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Returns the saved longitude.
     *
     * @return the longitude
     */
    public double getLongitude() {
        return longitude;
    }
}
