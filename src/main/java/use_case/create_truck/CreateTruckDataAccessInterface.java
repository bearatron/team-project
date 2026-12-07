package use_case.create_truck;

import entities.Location;
import entities.User;

/** Stores a new truck without replacing any existing truck. */
public interface CreateTruckDataAccessInterface {
    /**
     * Assigns a truck to an owner who does not already have one.
     *
     * @param owner the signed-in owner
     * @param name requested name, or empty for the first available numbered name
     * @param location starting location of the new truck
     * @return the result of the assignment
     */
    CreateTruckResult createTruck(User owner, String name, Location location);
}
