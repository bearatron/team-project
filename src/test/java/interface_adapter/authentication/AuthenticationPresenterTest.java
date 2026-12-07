package interface_adapter.authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entities.User;
import entities.UserType;
import interface_adapter.top_bar.TopBarViewModel;
import org.junit.jupiter.api.Test;
import use_case.login.LoginOutputData;

class AuthenticationPresenterTest {
    @Test
    void successfulLoginUpdatesTheTopBarUser() {
        final AuthenticationViewModel authenticationViewModel = new AuthenticationViewModel();
        final TopBarViewModel topBarViewModel = new TopBarViewModel();
        final AuthenticationPresenter presenter = new AuthenticationPresenter(
                authenticationViewModel, topBarViewModel);
        final User user = new User("sam", UserType.REVIEWER);

        presenter.prepareSuccessView(new LoginOutputData(user));

        assertEquals(user, authenticationViewModel.getCurrentUser());
        assertEquals("sam", topBarViewModel.getState().getUsername());
        assertEquals(UserType.REVIEWER, topBarViewModel.getState().getUserType());
    }
}
