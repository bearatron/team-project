package view;

import interface_adapter.test.TestViewModel;
import interface_adapter.test.TestViewModelListener;

import java.awt.*;
import javax.swing.*;

public class TestView extends JPanel implements TestViewModelListener {
    private final JLabel numLabel;
    private TestViewModel testViewModel;

    public TestView() {
        testViewModel = new TestViewModel();
        testViewModel.addListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        final JLabel title  = new JLabel("Test view", JLabel.CENTER);
        add(title, Component.CENTER_ALIGNMENT);

        numLabel = new JLabel(String.valueOf(testViewModel.getNum()), JLabel.CENTER);
        add(numLabel, Component.CENTER_ALIGNMENT);
    }

    @Override
    public void stateChanged() {
        numLabel.setText(String.valueOf(testViewModel.getNum()));
    }
}
