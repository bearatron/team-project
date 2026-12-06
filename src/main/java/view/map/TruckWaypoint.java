package view.map;

import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;

/**
 * A map waypoint for a food truck.
 *
 * @param name the truck's name (unique, case-insensitive)
 * @param position where the truck is
 */
record TruckWaypoint(String name, GeoPosition position) implements Waypoint {
    @Override
    public GeoPosition getPosition() {
        return position;
    }
}
