package entities;

import java.util.Objects;

/**
 * Location entity.
 */
public class Location {
    /** The starting location for newly registered food trucks. */
    public static final Location CAMPUS_CENTER = new Location(43.6629, -79.3957);

    private static final double MAX_LATITUDE = 90.0;
    private static final double MAX_LONGITUDE = 180.0;

    private final double latitude;
    private final double longitude;

    /**
     * Creates a new Location with the given latitude and longitude.
     *
     * @param latitude The latitude of the FoodTruck, within [-90, 90]
     * @param longitude The longitude of the FoodTruck, within [-180, 180]
     * @throws IllegalArgumentException if either value is out of range
     */
    public Location(double latitude, double longitude) {
        if (!(latitude >= -MAX_LATITUDE && latitude <= MAX_LATITUDE)) {
            throw new IllegalArgumentException(
                    "Latitude must be within [-90, 90]: " + latitude);
        }
        if (!(longitude >= -MAX_LONGITUDE && longitude <= MAX_LONGITUDE)) {
            throw new IllegalArgumentException(
                    "Longitude must be within [-180, 180]: " + longitude);
        }
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * Returns the latitude.
     *
     * @return the latitude
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Returns the longitude.
     *
     * @return the longitude
     */
    public double getLongitude() {
        return longitude;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Location location = (Location) o;
        return Double.compare(latitude, location.latitude) == 0
                && Double.compare(longitude, location.longitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }
}
