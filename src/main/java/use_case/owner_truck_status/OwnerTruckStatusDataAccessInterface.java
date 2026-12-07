package use_case.owner_truck_status;

import entities.User;

/** Looks up an owner's truck assignment. */
public interface OwnerTruckStatusDataAccessInterface {
    /**
     * Checks whether the owner has a truck.
     *
     * @param owner the authenticated owner
     * @return whether a truck is assigned
     */
    boolean hasTruck(User owner);
}
