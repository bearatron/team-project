package use_case.owner_truck_status;

import entities.User;
import entities.UserType;
import use_case.owner_truck_status.OwnerTruckStatusOutputData.Status;

/** Checks the owner's truck assignment without loading the truck's details. */
public class OwnerTruckStatusInteractor implements OwnerTruckStatusInputBoundary {
    private final OwnerTruckStatusDataAccessInterface assignmentDataAccess;
    private final OwnerTruckStatusOutputBoundary presenter;

    /**
     * Creates the assignment lookup use case.
     *
     * @param assignmentDataAccess the read-only assignment lookup
     * @param presenter the output boundary for the result
     */
    public OwnerTruckStatusInteractor(OwnerTruckStatusDataAccessInterface assignmentDataAccess,
                                      OwnerTruckStatusOutputBoundary presenter) {
        this.assignmentDataAccess = assignmentDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(OwnerTruckStatusInputData inputData) {
        final User user = inputData.user();
        final Status status;
        if (user == null || user.getUserType() != UserType.OWNER) {
            status = Status.NOT_OWNER;
        } else {
            status = lookupStatus(user);
        }
        presenter.present(new OwnerTruckStatusOutputData(status));
    }

    private Status lookupStatus(User owner) {
        try {
            return assignmentDataAccess.hasTruck(owner) ? Status.ASSIGNED : Status.UNASSIGNED;
        } catch (RuntimeException error) {
            return Status.UNAVAILABLE;
        }
    }
}
