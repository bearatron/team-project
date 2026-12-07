package use_case.view_owner_location;

import entities.FoodTruck;
import entities.Location;

/**
 * The View Owner Location Interactor: looks up where the logged-in owner's
 * truck is saved, so they can start moving it.
 */
public class ViewOwnerLocationInteractor implements ViewOwnerLocationInputBoundary {

    /** Shown when the user is not an owner or has no truck. */
    public static final String NO_TRUCK_MESSAGE = "You must be an owner with a registered truck.";

    /** Shown when the truck could not be loaded. */
    public static final String LOAD_FAILED_MESSAGE = "Could not load your truck's location.";

    private final ViewOwnerLocationDataAccessInterface dataAccessObject;
    private final ViewOwnerLocationOutputBoundary presenter;

    /**
     * Creates a new interactor for the View Owner Location Use Case.
     *
     * @param dataAccessObject the data access object for food trucks
     * @param presenter the output boundary to send results to
     */
    public ViewOwnerLocationInteractor(ViewOwnerLocationDataAccessInterface dataAccessObject,
                                       ViewOwnerLocationOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewOwnerLocationInputData inputData) {
        FoodTruck truck = null;
        boolean loadFailed = false;
        try {
            truck = dataAccessObject.getTruckByOwner(inputData.getUsername());
        } catch (RuntimeException ex) {
            loadFailed = true;
        }

        if (loadFailed) {
            presenter.prepareFailView(LOAD_FAILED_MESSAGE);
        } else if (truck == null || truck.getLocation() == null) {
            presenter.prepareFailView(NO_TRUCK_MESSAGE);
        } else {
            final Location location = truck.getLocation();
            presenter.prepareSuccessView(new ViewOwnerLocationOutputData(
                    truck.getName(), location.getLatitude(), location.getLongitude()));
        }
    }
}
