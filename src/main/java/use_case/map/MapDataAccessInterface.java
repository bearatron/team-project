package use_case.map;

import java.util.List;

/**
 * DAO interface for the Map Use Case.
 */
public interface MapDataAccessInterface {

    /**
     * Returns the map information of every food truck.
     *
     * @return the trucks to show on the map; empty if there are none
     */
    List<TruckMapInfo> getAllTruckMapInfo();
}
