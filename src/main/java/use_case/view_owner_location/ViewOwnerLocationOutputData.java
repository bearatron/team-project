package use_case.view_owner_location;

/**
 * Output Data for the View Owner Location Use Case: the owner's truck and
 * where it is currently saved.
 */
public class ViewOwnerLocationOutputData {

    private final String truckName;
    private final double latitude;
    private final double longitude;

    /**
     * Creates the output data for the owner's truck location.
     *
     * @param truckName the name of the owner's truck
     * @param latitude the saved latitude
     * @param longitude the saved longitude
     */
    public ViewOwnerLocationOutputData(String truckName, double latitude, double longitude) {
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
