package use_case.create_truck;

/** The assignment outcome and the saved truck name, if one was created. */
public record CreateTruckOutputData(CreateTruckResult result, String truckName) {
}
