package use_case.update_truck_location;

import entities.FoodTruck;
import entities.Location;

/**
 * The Update Truck Location Interactor: moves the logged-in owner's truck to
 * new coordinates and saves it.
 */
public class UpdateTruckLocationInteractor implements UpdateTruckLocationInputBoundary {

    /** Shown when the user is not an owner or has no truck. */
    public static final String NO_TRUCK_MESSAGE = "You must be an owner with a registered truck.";

    /** Shown when the coordinates are out of range. */
    public static final String INVALID_LOCATION_MESSAGE = "That location is not valid.";

    /** Shown when loading or saving the truck fails. */
    public static final String SAVE_FAILED_MESSAGE = "Could not save your location. Try again.";

    private final UpdateTruckLocationDataAccessInterface dataAccessObject;
    private final UpdateTruckLocationOutputBoundary presenter;

    /**
     * Creates a new interactor for the Update Truck Location Use Case.
     *
     * @param dataAccessObject the data access object for food trucks
     * @param presenter the output boundary to send results to
     */
    public UpdateTruckLocationInteractor(UpdateTruckLocationDataAccessInterface dataAccessObject,
                                         UpdateTruckLocationOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(UpdateTruckLocationInputData inputData) {
        final Location location = createLocation(inputData.getLatitude(), inputData.getLongitude());

        if (location == null) {
            presenter.prepareFailView(INVALID_LOCATION_MESSAGE);
        } else {
            try {
                moveTruck(inputData.getUsername(), location);
            } catch (RuntimeException ex) {
                presenter.prepareFailView(SAVE_FAILED_MESSAGE);
            }
        }
    }

    /**
     * Finds the owner's truck, moves it and saves it, then reports the result.
     *
     * @param username the owner's username
     * @param location the new location, already validated
     */
    private void moveTruck(String username, Location location) {
        final FoodTruck truck = dataAccessObject.getTruckByOwner(username);

        if (truck == null) {
            presenter.prepareFailView(NO_TRUCK_MESSAGE);
        } else {
            truck.updateLocation(location);
            dataAccessObject.saveTruck(username, truck);
            presenter.prepareSuccessView(new UpdateTruckLocationOutputData(
                    truck.getName(), location.getLatitude(), location.getLongitude()));
        }
    }

    /**
     * Builds a location from the given coordinates.
     *
     * @param latitude the latitude
     * @param longitude the longitude
     * @return the location, or null if the coordinates are out of range
     */
    private static Location createLocation(double latitude, double longitude) {
        Location location;
        try {
            location = new Location(latitude, longitude);
        } catch (IllegalArgumentException ex) {
            location = null;
        }
        return location;
    }
}
