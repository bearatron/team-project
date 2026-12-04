package interface_adapter.map;

import use_case.map.MapInputBoundary;

/**
 * The controller for the Map Use Case.
 */
public class MapController {
    private final MapInputBoundary mapUseCaseInteractor;

    /**
     * Creates the controller.
     *
     * @param mapUseCaseInteractor the interactor to run
     */
    public MapController(MapInputBoundary mapUseCaseInteractor) {
        this.mapUseCaseInteractor = mapUseCaseInteractor;
    }

    /**
     * Executes the Map Use Case.
     */
    public void execute() {
        mapUseCaseInteractor.execute();
    }
}
