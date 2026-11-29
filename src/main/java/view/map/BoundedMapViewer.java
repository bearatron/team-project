package view.map;

import org.jxmapviewer.JXMapViewer;

public class BoundedMapViewer extends JXMapViewer {
    private final int minZoom;
    private final int maxZoom;

    public BoundedMapViewer(int minZoom, int maxZoom) {
        this.minZoom = minZoom;
        this.maxZoom = maxZoom;
    }

    @Override
    public void setZoom(int zoom) {
        super.setZoom(Math.max(minZoom, Math.min(maxZoom, zoom)));
    }
}
