package interface_adapter.authentication;

import interface_adapter.top_bar.TopBarViewModel;
import use_case.logout.LogoutOutputBoundary;

/** Presents a cleared session after logout. */
public class LogoutPresenter implements LogoutOutputBoundary {
    private final AuthenticationViewModel viewModel;
    private final TopBarViewModel topBarViewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel shared authentication state
     * @param topBarViewModel top-bar account state
     */
    public LogoutPresenter(AuthenticationViewModel viewModel,
                           TopBarViewModel topBarViewModel) {
        this.viewModel = viewModel;
        this.topBarViewModel = topBarViewModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.setState(null, "You are logged out.", false);
        topBarViewModel.getState().resetUser();
        topBarViewModel.notifyUserChanged();
    }
}
