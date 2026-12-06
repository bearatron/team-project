package view;

import interface_adapter.map.MapState;
import interface_adapter.map.MapViewModel;
import interface_adapter.map.MapViewModelListener;
import interface_adapter.test.TestViewModel;
import interface_adapter.test.TestViewModelListener;
import use_case.map.TruckMapInfo;

import java.awt.*;
import java.util.List;
import javax.swing.*;

/**
 * A placeholder view for the details panel, used for testing.
 */
public class TestView extends JPanel implements TestViewModelListener, MapViewModelListener {
    private final JLabel numLabel;
    private final TestViewModel testViewModel;
    private final JLabel truckLabel;
    private final MapViewModel mapViewModel;

    /**
     * Creates the test view and registers it as a listener on its view model.
     */
    public TestView(TestViewModel testViewModel, MapViewModel mapViewModel) {
        this.testViewModel = testViewModel;
        testViewModel.addListener(this);
        this.mapViewModel = mapViewModel;
        this.mapViewModel.addListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        final JLabel title = new JLabel("Test view", JLabel.CENTER);
        add(title, Component.CENTER_ALIGNMENT);

        numLabel = new JLabel(String.valueOf(testViewModel.getNum()), JLabel.CENTER);
        add(numLabel, Component.CENTER_ALIGNMENT);

        truckLabel = new JLabel("No truck selected");
        add(truckLabel, Component.CENTER_ALIGNMENT);
    }

    @Override
    public void stateChanged() {
        numLabel.setText(String.valueOf(testViewModel.getNum()));
    }

    @Override
    public void selectionChanged() {
        MapState state = mapViewModel.getState();
        List<TruckMapInfo> truckList = state.getTrucks();
        String selectedTruckName = state.getSelectedTruckName();

        for (TruckMapInfo truck : truckList) {
            if (truck.name().equals(selectedTruckName)) {
                truckLabel.setText(truck.name());
                return;
            }
        }

        truckLabel.setText("No truck selected");
    }
}
