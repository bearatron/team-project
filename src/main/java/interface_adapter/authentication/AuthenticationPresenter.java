package interface_adapter.authentication;

import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/** Adapts login results to application session state. */
public class AuthenticationPresenter implements LoginOutputBoundary {
    private final AuthenticationViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel shared authentication state
     * @param viewManagerModel top-level navigation state
     */
    public AuthenticationPresenter(AuthenticationViewModel viewModel,
                                   ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        viewModel.setState(outputData.user(), "Welcome, " + outputData.user().getUserName() + ".",
                false);
        showDualPane();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(null, errorMessage, true);
    }

    private void showDualPane() {
        viewManagerModel.setState(AppViewName.DUAL_PANE);
        viewManagerModel.notifyViewChanged();
    }
}
