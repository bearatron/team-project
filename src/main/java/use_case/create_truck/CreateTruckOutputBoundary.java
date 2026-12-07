package use_case.create_truck;

/** Presents the outcome of truck assignment. */
public interface CreateTruckOutputBoundary {
    /**
     * Presents the result of the request.
     *
     * @param outputData the outcome and, on success, the saved truck name
     */
    void present(CreateTruckOutputData outputData);
}
