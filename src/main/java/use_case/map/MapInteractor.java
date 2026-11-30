package use_case.map;

import java.util.List;

/**
 * The Map Interactor.
 */
public class MapInteractor implements MapInputBoundary {
    private final MapDataAccessInterface mapDataAccessObject;
    private final MapOutputBoundary mapPresenter;

    /**
     * Creates the interactor.
     *
     * @param mapDataAccessInterface the DAO used to load the trucks
     * @param mapOutputBoundary the presenter that receives the result
     */
    public MapInteractor(MapDataAccessInterface mapDataAccessInterface,
                         MapOutputBoundary mapOutputBoundary) {
        this.mapDataAccessObject = mapDataAccessInterface;
        this.mapPresenter = mapOutputBoundary;
    }

    @Override
    public void execute() {
        final List<TruckMapInfo> trucks;
        try {
            trucks = mapDataAccessObject.getAllTruckMapInfo();
        } catch (RuntimeException ex) {
            mapPresenter.prepareFailView("Could not load food trucks: " + ex.getMessage());
            return;
        }

        mapPresenter.prepareSuccessView(new MapOutputData(trucks));
    }
}
