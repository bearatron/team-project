package interface_adapter.edit_truck;

import entities.Location;

/**
 * The state for the Edit Truck View Model.
 */
public class EditTruckState {
    private String truckId;
    private String truckName;
    private Location originalLocation;
    private Location pendingLocation;
    private String message;
    private String error;

    /**
     * Starts editing a truck's location.
     *
     * @param truckId the truck's id
     * @param truckName the truck's name
     * @param location the truck's saved location
     */
    public void startEditing(String truckId, String truckName, Location location) {
        this.truckId = truckId;
        this.truckName = truckName;
        this.originalLocation = location;
        this.pendingLocation = location;
        this.message = null;
        this.error = null;
    }

    /**
     * Stops editing and clears the state.
     */
    public void stopEditing() {
        truckId = null;
        truckName = null;
        originalLocation = null;
        pendingLocation = null;
        message = null;
        error = null;
    }

    /**
     * Returns whether an owner is currently editing a truck.
     *
     * @return true if a truck is being edited
     */
    public boolean isEditing() {
        return truckId != null;
    }

    /**
     * Returns whether the pending location differs from the saved one.
     *
     * @return true if there is an unsaved change
     */
    public boolean hasUnsavedChange() {
        return isEditing()
                && (Double.compare(pendingLocation.getLatitude(),
                originalLocation.getLatitude()) != 0
                || Double.compare(pendingLocation.getLongitude(),
                originalLocation.getLongitude()) != 0);
    }

    /**
     * Discards the pending location, going back to the saved one.
     */
    public void revertLocation() {
        pendingLocation = originalLocation;
    }

    public String getTruckId() {
        return truckId;
    }

    public String getTruckName() {
        return truckName;
    }

    public Location getOriginalLocation() {
        return originalLocation;
    }

    public Location getPendingLocation() {
        return pendingLocation;
    }

    public void setPendingLocation(Location pendingLocation) {
        this.pendingLocation = pendingLocation;
    }

    /**
     * Makes the pending location the saved one (for the presenter to call after a save).
     */
    public void commitPendingLocation() {
        originalLocation = pendingLocation;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
