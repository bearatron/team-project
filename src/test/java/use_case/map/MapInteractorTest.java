package use_case.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MapInteractorTest {

    private static final TruckMapInfo TRUCK_A = new TruckMapInfo("a1", "Truck A", 43.66, -79.39);
    private static final TruckMapInfo TRUCK_B = new TruckMapInfo("b1", "Truck B", 43.67, -79.40);

    @Test
    void successPassesAllTrucksToPresenter() {
        RecordingPresenter presenter = new RecordingPresenter();
        MapInteractor interactor =
                new MapInteractor(() -> List.of(TRUCK_A, TRUCK_B), presenter);

        interactor.execute();

        assertEquals(List.of(TRUCK_A, TRUCK_B), presenter.output.getTrucks());
        assertNull(presenter.error);
    }

    @Test
    void successWithNoTrucksGivesEmptyList() {
        RecordingPresenter presenter = new RecordingPresenter();
        MapInteractor interactor = new MapInteractor(List::of, presenter);

        interactor.execute();

        assertTrue(presenter.output.getTrucks().isEmpty());
        assertNull(presenter.error);
    }

    @Test
    void dataAccessFailureCallsFailView() {
        RecordingPresenter presenter = new RecordingPresenter();
        MapInteractor interactor = new MapInteractor(() -> {
            throw new IllegalStateException("boom");
        }, presenter);

        interactor.execute();

        assertEquals("Could not load food trucks: boom", presenter.error);
        assertNull(presenter.output);
    }

    /** A presenter that records what the interactor sent it. */
    private static class RecordingPresenter implements MapOutputBoundary {
        private MapOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(MapOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
