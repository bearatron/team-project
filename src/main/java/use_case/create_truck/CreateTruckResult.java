package use_case.create_truck;

/** Result of assigning a new truck to the signed-in owner. */
public enum CreateTruckResult {
    CREATED,
    NAME_REQUIRED,
    NAME_TAKEN,
    ALREADY_ASSIGNED,
    OWNER_REQUIRED,
    SAVE_FAILED
}
