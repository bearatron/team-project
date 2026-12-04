package use_case.map;

/**
 * A lightweight object to store info about a food truck for display on the map.
 *
 * @param id the truck's identifier
 * @param name the truck's name
 * @param latitude the truck's latitude
 * @param longitude the truck's longitude
 */
public record TruckMapInfo(String id, String name, double latitude, double longitude) {
}
