package use_case.sort_reviews;

public class TruckNotFoundException extends RuntimeException {
    public TruckNotFoundException(String truckId) {
        super("No truck with id: " + truckId);
    }
}
