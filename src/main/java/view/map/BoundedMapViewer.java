package view.map;

import org.jxmapviewer.JXMapViewer;

/**
 * A map viewer whose zoom level is restricted to a fixed range.
 */
public class BoundedMapViewer extends JXMapViewer {
    private final int minZoom;
    private final int maxZoom;

    /**
     * Creates a map viewer that clamps its zoom level to the given range.
     *
     * @param minZoom the lowest zoom level allowed
     * @param maxZoom the highest zoom level allowed
     */
    public BoundedMapViewer(int minZoom, int maxZoom) {
        this.minZoom = minZoom;
        this.maxZoom = maxZoom;
    }

    @Override
    public void setZoom(int zoom) {
        super.setZoom(Math.max(minZoom, Math.min(maxZoom, zoom)));
    }
}
