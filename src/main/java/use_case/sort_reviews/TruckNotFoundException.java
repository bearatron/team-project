package use_case.sort_reviews;

/**
 * Thrown when a truck is requested by an identifier that no truck has.
 */
public class TruckNotFoundException extends RuntimeException {
    /**
     * Creates the exception for an identifier that matched no truck.
     *
     * @param truckId the identifier that was not found
     */
    public TruckNotFoundException(String truckId) {
        super("No truck with id: " + truckId);
    }
}
