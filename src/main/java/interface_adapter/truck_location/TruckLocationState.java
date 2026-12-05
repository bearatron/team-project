package interface_adapter.truck_location;

/**
 * The state for the Truck Location View Model: the owner's truck, where it is
 * saved, where the owner has moved the pin to, and any message to show.
 *
 * <p>While {@link #isEditing()} is true, clicks on the map move the pending
 * location instead of selecting trucks.
 */
public class TruckLocationState {
    private boolean editing;
    private String truckName;
    private double savedLatitude;
    private double savedLongitude;
    private double pendingLatitude;
    private double pendingLongitude;
    private String errorMessage;
    private String successMessage;

    /**
     * Starts editing the given truck, with the pin at its saved location.
     *
     * @param name the truck's name
     * @param latitude the saved latitude
     * @param longitude the saved longitude
     */
    public void startEditing(String name, double latitude, double longitude) {
        editing = true;
        truckName = name;
        savedLatitude = latitude;
        savedLongitude = longitude;
        pendingLatitude = latitude;
        pendingLongitude = longitude;
        clearMessages();
    }

    /**
     * Stops editing, discarding any unsaved move, so map clicks select trucks again.
     */
    public void stopEditing() {
        editing = false;
        pendingLatitude = savedLatitude;
        pendingLongitude = savedLongitude;
        clearMessages();
    }

    /**
     * Moves the pin to a new, unsaved location.
     *
     * @param latitude the new latitude
     * @param longitude the new longitude
     */
    public void movePin(double latitude, double longitude) {
        pendingLatitude = latitude;
        pendingLongitude = longitude;
        clearMessages();
    }

    /**
     * Moves the pin back to the saved location.
     */
    public void revert() {
        pendingLatitude = savedLatitude;
        pendingLongitude = savedLongitude;
        clearMessages();
    }

    /**
     * Records that the truck is now saved at the given location.
     *
     * @param latitude the saved latitude
     * @param longitude the saved longitude
     */
    public void markSaved(double latitude, double longitude) {
        savedLatitude = latitude;
        savedLongitude = longitude;
        pendingLatitude = latitude;
        pendingLongitude = longitude;
    }

    /**
     * Returns whether the pin has been moved away from the saved location.
     *
     * @return true if there is an unsaved move
     */
    public boolean hasUnsavedChange() {
        return editing
                && (Double.compare(pendingLatitude, savedLatitude) != 0
                || Double.compare(pendingLongitude, savedLongitude) != 0);
    }

    /**
     * Returns whether the owner is currently moving their truck.
     *
     * @return true while editing
     */
    public boolean isEditing() {
        return editing;
    }

    /**
     * Returns the name of the truck being edited.
     *
     * @return the truck's name, or null if no truck has been loaded
     */
    public String getTruckName() {
        return truckName;
    }

    /**
     * Returns the latitude the pin is currently at.
     *
     * @return the pending latitude
     */
    public double getPendingLatitude() {
        return pendingLatitude;
    }

    /**
     * Returns the longitude the pin is currently at.
     *
     * @return the pending longitude
     */
    public double getPendingLongitude() {
        return pendingLongitude;
    }

    /**
     * Returns the error message to show, or null if there is no error.
     *
     * @return the error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message to show.
     *
     * @param errorMessage the error message, or null to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Returns the success message to show, or null if there is none.
     *
     * @return the success message
     */
    public String getSuccessMessage() {
        return successMessage;
    }

    /**
     * Sets the success message to show.
     *
     * @param successMessage the success message, or null to clear it
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    private void clearMessages() {
        errorMessage = null;
        successMessage = null;
    }
}
