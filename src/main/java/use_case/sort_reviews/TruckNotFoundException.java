package use_case.sort_reviews;

/**
 * Thrown when a truck is requested by an identifier that no truck has.
 */
public class TruckNotFoundException extends RuntimeException {
    /**
     * Creates the exception for an identifier that matched no truck.
     *
     * @param truckName the name of the truck that was not found
     */
    public TruckNotFoundException(String truckName) {
        super("No truck with name: " + truckName);
    }
}
