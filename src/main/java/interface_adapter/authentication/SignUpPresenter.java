package interface_adapter.authentication;

import interface_adapter.top_bar.TopBarViewModel;
import use_case.signup.SignUpOutputBoundary;
import use_case.signup.SignUpOutputData;

/** Presents sign-up results through the shared authentication state. */
public class SignUpPresenter implements SignUpOutputBoundary {
    private final AuthenticationViewModel viewModel;
    private final TopBarViewModel topBarViewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel shared authentication state
     * @param topBarViewModel top-bar session state
     */
    public SignUpPresenter(AuthenticationViewModel viewModel,
                           TopBarViewModel topBarViewModel) {
        this.viewModel = viewModel;
        this.topBarViewModel = topBarViewModel;
    }

    @Override
    public void prepareSuccessView(SignUpOutputData outputData) {
        topBarViewModel.getState().setUser(outputData.user().getUserName(),
                outputData.user().getUserType());
        topBarViewModel.notifyUserChanged();
        viewModel.setState(outputData.user(),
                "Account created. Welcome, " + outputData.user().getUserName() + ".", false);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(null, errorMessage, true);
    }
}
