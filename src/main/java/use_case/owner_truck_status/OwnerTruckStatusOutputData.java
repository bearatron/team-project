package use_case.owner_truck_status;

/** The result of checking an account's truck assignment. */
public record OwnerTruckStatusOutputData(Status status) {
    /** Outcomes of the assignment check. */
    public enum Status {
        NOT_OWNER,
        ASSIGNED,
        UNASSIGNED,
        UNAVAILABLE
    }
}
