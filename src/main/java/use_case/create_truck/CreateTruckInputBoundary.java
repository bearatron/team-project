package use_case.create_truck;

/** Runs truck assignment for the current owner. */
public interface CreateTruckInputBoundary {
    /**
     * Creates a truck from the submitted input.
     *
     * @param inputData the submitted truck information
     */
    void execute(CreateTruckInputData inputData);
}
