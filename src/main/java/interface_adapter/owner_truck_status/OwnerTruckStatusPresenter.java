package interface_adapter.owner_truck_status;

import interface_adapter.top_bar.OwnerTruckAction;
import interface_adapter.top_bar.TopBarViewModel;
import use_case.owner_truck_status.OwnerTruckStatusOutputBoundary;
import use_case.owner_truck_status.OwnerTruckStatusOutputData;

/** Translates truck assignment status into the top bar action. */
public class OwnerTruckStatusPresenter implements OwnerTruckStatusOutputBoundary {
    private final TopBarViewModel topBarViewModel;

    /**
     * Creates the presenter.
     *
     * @param topBarViewModel the top bar's state
     */
    public OwnerTruckStatusPresenter(TopBarViewModel topBarViewModel) {
        this.topBarViewModel = topBarViewModel;
    }

    @Override
    public void present(OwnerTruckStatusOutputData outputData) {
        final OwnerTruckAction action = switch (outputData.status()) {
            case ASSIGNED -> OwnerTruckAction.EDIT;
            case UNASSIGNED -> OwnerTruckAction.CREATE;
            case UNAVAILABLE -> OwnerTruckAction.CHECK;
            case NOT_OWNER -> OwnerTruckAction.NONE;
        };
        topBarViewModel.getState().setOwnerTruckAction(action);
        topBarViewModel.notifyUserChanged();
    }
}
