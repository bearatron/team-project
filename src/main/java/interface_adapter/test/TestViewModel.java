package interface_adapter.test;

import interface_adapter.details.DetailsViewName;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Test View.
 */
public class TestViewModel {
    private int num;
    public static final DetailsViewName VIEW_NAME = DetailsViewName.TEST;
    private final List<TestViewModelListener> listeners = new ArrayList<>();

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener the listener to add
     */
    public void addListener(TestViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the test view state changed.
     */
    public void notifyStateChanged() {
        for (TestViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
