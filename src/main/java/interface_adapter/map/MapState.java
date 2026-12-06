package interface_adapter.map;

import use_case.map.TruckMapInfo;

import java.util.List;

/**
 * The state for the Map View Model.
 */
public class MapState {
    private String selectedTruckName;
    private List<TruckMapInfo> trucks = List.of();
    private String error;

    /**
     * Returns the id of the selected truck.
     *
     * @return the selected truck's id, or {@code null} if none is selected
     */
    public String getSelectedTruckName() {
        return selectedTruckName;
    }

    /**
     * Sets the selected truck.
     *
     * @param selectedTruckName the truck's id, or {@code null} for no selection
     */
    public void setSelectedTruckName(String selectedTruckName) {
        this.selectedTruckName = selectedTruckName;
    }

    /**
     * Returns the trucks to draw on the map.
     *
     * @return the trucks; empty if none are loaded
     */
    public List<TruckMapInfo> getTrucks() {
        return trucks;
    }

    /**
     * Sets the trucks to draw on the map.
     *
     * @param trucks the trucks
     */
    public void setTrucks(List<TruckMapInfo> trucks) {
        this.trucks = trucks;
    }

    /**
     * Returns the error message, if the last load failed.
     *
     * @return the error message, or {@code null} if there is none
     */
    public String getError() {
        return error;
    }

    /**
     * Sets the error message.
     *
     * @param error the error message, or {@code null} to clear it
     */
    public void setError(String error) {
        this.error = error;
    }
}
