package use_case.owner_truck_status;

import entities.User;

/** The authenticated account, or {@code null} for a guest. */
public record OwnerTruckStatusInputData(User user) {
}
