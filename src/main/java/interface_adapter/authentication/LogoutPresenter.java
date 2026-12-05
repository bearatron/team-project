package interface_adapter.authentication;

import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import use_case.logout.LogoutOutputBoundary;

/** Presents a cleared session after logout. */
public class LogoutPresenter implements LogoutOutputBoundary {
    private final AuthenticationViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel shared authentication state
     * @param viewManagerModel top-level navigation state
     */
    public LogoutPresenter(AuthenticationViewModel viewModel,
                           ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.setState(null, "You are logged out.", false);
        viewManagerModel.setState(AppViewName.DUAL_PANE);
        viewManagerModel.notifyViewChanged();
    }
}
