package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModelListener;
import interface_adapter.map.MapController;
import interface_adapter.map.MapState;
import interface_adapter.map.MapViewModel;
import interface_adapter.map.MapViewModelListener;
import use_case.map.MapInputBoundary;
import use_case.map.TruckMapInfo;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

/**
 * The view showing the campus map on the left pane. It is always visible.
 */
public class MapView extends JPanel implements MapViewModelListener, ViewManagerModelListener {
    private MapViewModel mapViewModel;
    private MapController mapController;
    private final JPanel listPanel = new JPanel();
    private final JLabel selectedLabel;
    private final JButton loadTrucksBtn;

    /**
     * Constructs a MapView, displaying an interactive map with pins representing food trucks.
     */
    public MapView(MapViewModel mapViewModel) {
        this.mapViewModel = mapViewModel;
        mapViewModel.addListener(this);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.lightGray);

        JLabel label = new JLabel("Map goes here", JLabel.CENTER);
        add(label);

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        add(new JScrollPane(listPanel), BorderLayout.CENTER);

        selectedLabel = new JLabel("Nothing selected");
        add(selectedLabel);

        loadTrucksBtn = new JButton("load trucks");
        loadTrucksBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mapController.execute();
            }
        });
        add(loadTrucksBtn);
    }

    public void setMapController(MapController mapController) {
        this.mapController = mapController;
    }


    @Override
    public void stateChanged() {
        final MapState state = mapViewModel.getState();

        listPanel.removeAll();
        if (state.getError() != null) {
            listPanel.add(new JLabel(state.getError()));
        } else {
            for (TruckMapInfo truck : state.getTrucks()) {
                listPanel.add(new JLabel(truck.name()));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    @Override
    public void selectionChanged() {
        syncSelection();
    }

    public void syncSelection() {
        selectedLabel.setText(mapViewModel.getState().getSelectedTruckId());
    }

    @Override
    public void viewChanged() {
    }
}
