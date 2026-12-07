package use_case.edit_truck_location;

/**
 * The Input Data for the Edit Truck Location Use Case.
 */
public class EditTruckLocationInputData {

    private final String username;
    private final double latitude;
    private final double longitude;

    /**
     * Creates the input data for moving the logged-in owner's truck.
     *
     * @param username the username of the logged-in user
     * @param latitude the new latitude
     * @param longitude the new longitude
     */
    public EditTruckLocationInputData(String username, double latitude, double longitude) {
        this.username = username;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    String getUsername() {
        return username;
    }

    double getLatitude() {
        return latitude;
    }

    double getLongitude() {
        return longitude;
    }
}
