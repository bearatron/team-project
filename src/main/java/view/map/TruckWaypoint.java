package view.map;

import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;

/**
 * A map waypoint for a food truck.
 *
 * @param id the truck's identifier
 * @param name the truck's name
 * @param position where the truck is
 */
record TruckWaypoint(String id, String name, GeoPosition position) implements Waypoint {
    @Override
    public GeoPosition getPosition() {
        return position;
    }
}
