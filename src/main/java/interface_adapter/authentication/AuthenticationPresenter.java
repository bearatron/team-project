package interface_adapter.authentication;

import interface_adapter.top_bar.TopBarViewModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/** Adapts login results to application session state. */
public class AuthenticationPresenter implements LoginOutputBoundary {
    private final AuthenticationViewModel viewModel;
    private final TopBarViewModel topBarViewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel shared authentication state
     * @param topBarViewModel top-bar session display state
     */
    public AuthenticationPresenter(AuthenticationViewModel viewModel,
                                   TopBarViewModel topBarViewModel) {
        this.viewModel = viewModel;
        this.topBarViewModel = topBarViewModel;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        topBarViewModel.getState().setUser(outputData.user().getUserName(),
                outputData.user().getUserType());
        topBarViewModel.notifyUserChanged();
        viewModel.setState(outputData.user(), "Welcome, " + outputData.user().getUserName() + ".",
                false);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(null, errorMessage, true);
    }
}
