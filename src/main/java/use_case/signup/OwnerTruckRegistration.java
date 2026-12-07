package use_case.signup;

import entities.Location;

/** The truck to save with a new owner account. */
public record OwnerTruckRegistration(String name, Location location) {
}
