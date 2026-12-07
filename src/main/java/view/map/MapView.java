package view.map;

import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import interface_adapter.ViewManagerModelListener;
import interface_adapter.location_form.LocationFormState;
import interface_adapter.location_form.LocationFormViewModel;
import interface_adapter.map.MapController;
import interface_adapter.map.MapState;
import interface_adapter.map.MapViewModel;
import interface_adapter.map.MapViewModelListener;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.viewer.*;
import use_case.map.TruckMapInfo;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import javax.swing.*;

/**
 * The view showing the campus map on the left pane. It is always visible.
 */
public class MapView extends JPanel implements MapViewModelListener, ViewManagerModelListener {
    // Roughly the center of the UofT campus
    private static final GeoPosition CAMPUS_CENTER = new GeoPosition(43.6629, -79.3957);
    // zoom levels are between [0, 19], where 0 is the closest zoom in
    private static final int INITIAL_ZOOM_LEVEL = 4;
    private static final int MIN_ZOOM_LEVEL = 0;
    private static final int MAX_ZOOM_LEVEL = 4;
    private static final int LABEL_MAX_ZOOM = 2;
    private static final int MAX_LABEL_CHARS = 20;
    private static final int PIN_RADIUS = 9;
    private static final int PIN_DOT_RADIUS = 3;
    private static final Color SELECTED_COLOR = new Color(255, 28, 39);
    private static final Color UNSELECTED_COLOR = new Color(25, 129, 255);
    private static final Shape PIN_SHAPE = createPinShape();

    private LocationFormViewModel locationFormViewModel;
    private final MapViewModel mapViewModel;
    private MapController mapController;
    private final ViewManagerModel viewManagerModel;

    private final JXMapViewer mapViewer;
    private final WaypointPainter<TruckWaypoint> waypointPainter = new WaypointPainter<>();
    private List<TruckWaypoint> pins = List.of();

    private static final Color ERROR_BACKGROUND = new Color(255, 225, 225);
    private static final Color ERROR_FOREGROUND = new Color(160, 0, 0);
    private static final int ERROR_PADDING = 6;

    private final JLabel errorLabel = new JLabel();

    /**
     * Constructs a MapView, displaying an interactive map with pins representing food trucks.
     * Registers itself as a listener on both given models.
     *
     * @param mapViewModel the view model holding the trucks, selection and error state
     * @param viewManagerModel the model of the top-level view; used to reload the trucks
     *     whenever the dual pane view is shown
     */
    public MapView(MapViewModel mapViewModel, ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;
        this.mapViewModel = mapViewModel;
        mapViewModel.addListener(this);
        viewManagerModel.addListener(this);

        mapViewer = new BoundedMapViewer(MIN_ZOOM_LEVEL, MAX_ZOOM_LEVEL);

        TileFactoryInfo info = new OSMTileFactoryInfo(
                "OpenStreetMap", "https://tile.openstreetmap.org"
        );
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        tileFactory.setThreadPoolSize(8); // number of threads downloading tiles
        mapViewer.setTileFactory(tileFactory);

        mapViewer.setZoom(INITIAL_ZOOM_LEVEL);
        mapViewer.setCenterPosition(CAMPUS_CENTER);

        PanMouseInputListener panListener = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(panListener);
        mapViewer.addMouseMotionListener(panListener);
        mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursor(mapViewer));

        initPins();
        initPinClicks();

        errorLabel.setOpaque(true);
        errorLabel.setBackground(ERROR_BACKGROUND);
        errorLabel.setForeground(ERROR_FOREGROUND);
        errorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        errorLabel.setBorder(BorderFactory.createEmptyBorder(
                ERROR_PADDING, ERROR_PADDING, ERROR_PADDING, ERROR_PADDING));
        errorLabel.setVisible(false);

        setLayout(new BorderLayout());
        add(mapViewer, BorderLayout.CENTER);
        add(errorLabel, BorderLayout.SOUTH);
    }

    private static Shape createPinShape() {
        final Path2D tip = new Path2D.Double();
        tip.moveTo(0, 0);
        tip.lineTo(-PIN_RADIUS * 0.85, -PIN_RADIUS * 1.5);
        tip.lineTo(PIN_RADIUS * 0.85, -PIN_RADIUS * 1.5);
        tip.closePath();
        Ellipse2D head = new Ellipse2D.Double(
                -PIN_RADIUS, -3 * PIN_RADIUS, 2 * PIN_RADIUS, 2 * PIN_RADIUS);
        final Area shape = new Area(tip);
        shape.add(new Area(head));
        return shape;
    }

    private void drawPin(Graphics2D g, JXMapViewer map, TruckWaypoint wp, boolean selected) {
        final Point2D p = map.getTileFactory().geoToPixel(wp.getPosition(), map.getZoom());

        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(p.getX(), p.getY());

        g2.setColor(selected ? SELECTED_COLOR : UNSELECTED_COLOR);
        g2.fill(PIN_SHAPE);
        g2.setColor(Color.DARK_GRAY);
        g2.draw(PIN_SHAPE);

        Ellipse2D dot = new Ellipse2D.Double(
                -PIN_DOT_RADIUS, -2 * PIN_RADIUS - PIN_DOT_RADIUS,
                2 * PIN_DOT_RADIUS, 2 * PIN_DOT_RADIUS);
        g2.setColor(Color.WHITE);
        g2.fill(dot);
        g2.setColor(Color.DARK_GRAY);
        g2.draw(dot);

        /* pin label */

        // only show labels when zoomed in enough (smaller zoom number = closer)
        final boolean showLabel = map.getZoom() <= LABEL_MAX_ZOOM
                || wp.name().equals(mapViewModel.getState().getSelectedTruckName());
        if (showLabel) {
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 12f));
            final FontMetrics fm = g2.getFontMetrics();
            final String label = wp.name().length() > MAX_LABEL_CHARS
                    ? wp.name().substring(0, MAX_LABEL_CHARS - 1) + "…"
                    : wp.name();
            final int textWidth = fm.stringWidth(label);

            // centered under the pin tip
            final int textX = PIN_RADIUS + 4;
            final int textY = -2 * PIN_RADIUS + fm.getAscent() / 2;

            // background so the text is readable over map tiles
            g2.setColor(new Color(255, 255, 255, 200));
            g2.fillRoundRect(textX - 4, textY - fm.getAscent() - 1,
                    textWidth + 8, fm.getHeight() + 2, 6, 6);

            g2.setColor(Color.BLACK);
            g2.drawString(label, textX, textY);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
        g2.dispose();
    }

    private void initPins() {
        waypointPainter.setRenderer((g, map, wp) -> {
            if (!wp.name().equals(mapViewModel.getState().getSelectedTruckName())) {
                drawPin(g, map, displayedPin(wp), false);
            }
        });

        mapViewer.setOverlayPainter((g, map, width, height) -> {
            // 1. draw every unselected pin (arbitrary order, but they're all the same level)
            waypointPainter.paint(g, map, width, height);

            // 2. draw the selected pin on top
            final String selectedId = mapViewModel.getState().getSelectedTruckName();
            for (TruckWaypoint pin : pins) {
                if (pin.name().equals(selectedId)) {
                    final Rectangle view = map.getViewportBounds();
                    final Graphics2D g2 = (Graphics2D) g.create();
                    g2.translate(-view.getX(), -view.getY());
                    drawPin(g2, map, displayedPin(pin), true);
                    g2.dispose();
                    break;
                }
            }
        });
    }

    private void initPinClicks() {
        mapViewer.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                if (isRelocating()) {
                    // the owner is moving their truck: the click moves their pin instead
                    final GeoPosition clicked = mapViewer.convertPointToGeoPosition(e.getPoint());
                    locationFormViewModel.getState()
                            .movePin(clicked.getLatitude(), clicked.getLongitude());
                    locationFormViewModel.notifyStateChanged();
                    return;
                }
                final TruckWaypoint hit = pinAt(e.getPoint());
                final MapState state = mapViewModel.getState();
                state.setSelectedTruckName(hit == null ? null : hit.name());
                mapViewModel.notifySelectionChanged();
            }
        });
    }

    /**
     * Returns whether the owner is currently moving their truck on the map.
     *
     * @return true while the Edit my truck screen is editing the location
     */
    private boolean isRelocating() {
        return locationFormViewModel != null && locationFormViewModel.getState().isEditing();
    }

    /**
     * Returns the pin as it should be drawn. The owner's truck is drawn where they
     * moved it, even before the new location is saved.
     *
     * @param pin the pin at its saved position
     * @return the pin at its pending position if it is being moved, otherwise the same pin
     */
    private TruckWaypoint displayedPin(TruckWaypoint pin) {
        TruckWaypoint result = pin;
        if (isRelocating()) {
            final LocationFormState state = locationFormViewModel.getState();
            if (pin.name().equals(state.getTruckName())) {
                result = new TruckWaypoint(pin.name(), new GeoPosition(
                        state.getPendingLatitude(), state.getPendingLongitude()));
            }
        }
        return result;
    }

    /**
     * Sets the view model of the owner's truck location. While it is editing,
     * clicks move the owner's pin instead of selecting trucks.
     *
     * @param locationFormViewModel the Location Form view model
     */
    public void setLocationFormViewModel(LocationFormViewModel locationFormViewModel) {
        this.locationFormViewModel = locationFormViewModel;
        locationFormViewModel.addListener(mapViewer::repaint);
    }

    private TruckWaypoint pinAt(Point click) {
        final String selectedId = mapViewModel.getState().getSelectedTruckName();

        // check if the user is clicking the selected pin first since
        // the selected pin will always be drawn on top
        for (final TruckWaypoint pin : pins) {
            if (pin.name().equals(selectedId) && hits(pin, click)) {
                return pin;
            }
        }

        // iterate backwards to ensure pins drawn on top are detected first
        for (final TruckWaypoint pin : pins.reversed()) {
            if (hits(pin, click)) {
                return pin;
            }
        }
        return null;
    }

    private boolean hits(TruckWaypoint pin, Point click) {
        final Rectangle view = mapViewer.getViewportBounds();
        final Point2D p = mapViewer.getTileFactory()
                .geoToPixel(pin.getPosition(), mapViewer.getZoom());
        final double localX = click.getX() - (p.getX() - view.getX());
        final double localY = click.getY() - (p.getY() - view.getY());
        return PIN_SHAPE.contains(localX, localY);
    }

    /**
     * Sets the controller used to load the trucks.
     *
     * @param mapController the controller to run when the trucks need to be loaded
     */
    public void setMapController(MapController mapController) {
        this.mapController = mapController;
    }

    @Override
    public void stateChanged() {
        final MapState state = mapViewModel.getState();

        final List<TruckWaypoint> newPins = new ArrayList<>();
        for (TruckMapInfo truck : state.getTrucks()) {
            newPins.add(new TruckWaypoint(truck.name(),
                    new GeoPosition(truck.latitude(), truck.longitude())));
        }
        pins = newPins;
        waypointPainter.setWaypoints(new HashSet<>(newPins));
        mapViewer.repaint();

        final String error = state.getError();
        errorLabel.setText(error == null ? "" : error);
        errorLabel.setToolTipText(error);
        errorLabel.setVisible(error != null);
        revalidate();
    }

    @Override
    public void selectionChanged() {
        mapViewer.repaint();
    }

    /**
     * Loads the trucks whenever the top-level view changes to the dual pane.
     */
    @Override
    public void viewChanged() {
        if (viewManagerModel.getCurrentViewName() == AppViewName.DUAL_PANE) {
            mapController.execute();
        }
    }
}
