package interface_adapter.authentication;

import interface_adapter.AppViewName;
import interface_adapter.ViewManagerModel;
import use_case.signup.SignUpOutputBoundary;
import use_case.signup.SignUpOutputData;

/** Presents sign-up results through the shared authentication state. */
public class SignUpPresenter implements SignUpOutputBoundary {
    private final AuthenticationViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel shared authentication state
     * @param viewManagerModel top-level navigation state
     */
    public SignUpPresenter(AuthenticationViewModel viewModel,
                           ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(SignUpOutputData outputData) {
        viewModel.setState(outputData.user(),
                "Account created. Welcome, " + outputData.user().getUserName() + ".", false);
        viewManagerModel.setState(AppViewName.DUAL_PANE);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(null, errorMessage, true);
    }
}
