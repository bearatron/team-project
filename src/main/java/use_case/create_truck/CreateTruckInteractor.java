package use_case.create_truck;

import entities.Location;
import entities.User;
import entities.UserType;
import use_case.current_user.CurrentUserDataAccessInterface;

/** Lets a signed-in owner create their first truck. */
public class CreateTruckInteractor {
    private final CurrentUserDataAccessInterface currentUserDataAccess;
    private final CreateTruckDataAccessInterface truckDataAccess;

    /**
     * Creates the truck assignment use case.
     *
     * @param currentUserDataAccess the active session
     * @param truckDataAccess persistent truck assignment storage
     */
    public CreateTruckInteractor(CurrentUserDataAccessInterface currentUserDataAccess,
                                 CreateTruckDataAccessInterface truckDataAccess) {
        this.currentUserDataAccess = currentUserDataAccess;
        this.truckDataAccess = truckDataAccess;
    }

    /**
     * Attempts to assign a truck to the current owner.
     *
     * @param requestedName required truck name
     * @return result for the truck creation form
     */
    public CreateTruckResult execute(String requestedName) {
        final User owner = currentUserDataAccess.getCurrentUser();
        if (owner == null || owner.getUserType() != UserType.OWNER) {
            return CreateTruckResult.OWNER_REQUIRED;
        }
        final String name = requestedName == null ? "" : requestedName.strip();
        if (name.isEmpty()) {
            return CreateTruckResult.NAME_REQUIRED;
        }
        return truckDataAccess.createTruck(owner, name, Location.CAMPUS_CENTER);
    }
}
