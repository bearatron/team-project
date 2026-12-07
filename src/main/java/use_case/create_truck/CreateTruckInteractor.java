package use_case.create_truck;

import entities.Location;
import entities.User;
import entities.UserType;
import use_case.current_user.CurrentUserDataAccessInterface;

/** Lets a signed-in owner create their first truck. */
public class CreateTruckInteractor implements CreateTruckInputBoundary {
    private final CurrentUserDataAccessInterface currentUserDataAccess;
    private final CreateTruckDataAccessInterface truckDataAccess;
    private final CreateTruckOutputBoundary presenter;

    /**
     * Creates the truck assignment use case.
     *
     * @param currentUserDataAccess the active session
     * @param truckDataAccess persistent truck assignment storage
     * @param presenter output boundary for the result
     */
    public CreateTruckInteractor(CurrentUserDataAccessInterface currentUserDataAccess,
                                 CreateTruckDataAccessInterface truckDataAccess, CreateTruckOutputBoundary presenter) {
        this.currentUserDataAccess = currentUserDataAccess;
        this.truckDataAccess = truckDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(CreateTruckInputData inputData) {
        final User owner = currentUserDataAccess.getCurrentUser();
        if (owner == null || owner.getUserType() != UserType.OWNER) {
            presenter.present(new CreateTruckOutputData(CreateTruckResult.OWNER_REQUIRED, null));
            return;
        }
        final String requestedName = inputData.truckName();
        final String name = requestedName == null ? "" : requestedName.strip();
        if (name.isEmpty()) {
            presenter.present(new CreateTruckOutputData(CreateTruckResult.NAME_REQUIRED, null));
            return;
        }
        final CreateTruckResult result = truckDataAccess.createTruck(owner, name, Location.CAMPUS_CENTER);
        presenter.present(new CreateTruckOutputData(result, result == CreateTruckResult.CREATED ? name : null));
    }
}
