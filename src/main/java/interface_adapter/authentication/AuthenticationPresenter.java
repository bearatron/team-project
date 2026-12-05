package interface_adapter.authentication;

import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;
import use_case.logout.LogoutOutputBoundary;
import use_case.signup.SignUpOutputBoundary;
import use_case.signup.SignUpOutputData;

/** Adapts login, signup, and logout results to application session state. */
public class AuthenticationPresenter implements LoginOutputBoundary,
        SignUpOutputBoundary, LogoutOutputBoundary {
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
    public void prepareSuccessView(SignUpOutputData outputData) {
        final String message = outputData.truckName() == null
                ? "Account created. Welcome, " + outputData.user().getUserName() + "."
                : "Account and " + outputData.truckName() + " created.";
        viewModel.setState(outputData.user(), message, false);
        showDualPane();
    }

    @Override
    public void prepareSuccessView() {
        viewModel.setState(null, "You are logged out.", false);
        viewManagerModel.setState(AppViewName.LOGIN);
        viewManagerModel.notifyViewChanged();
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
