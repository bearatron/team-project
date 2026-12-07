package interface_adapter.authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import entities.User;
import entities.UserType;
import interface_adapter.top_bar.TopBarViewModel;
import org.junit.jupiter.api.Test;

class LogoutPresenterTest {
    @Test
    void clearsAuthenticationAndTopBarState() {
        final AuthenticationViewModel authenticationViewModel = new AuthenticationViewModel();
        final TopBarViewModel topBarViewModel = new TopBarViewModel();
        final User user = new User("sam", UserType.REVIEWER);
        authenticationViewModel.setState(user, "Welcome, sam.", false);
        topBarViewModel.getState().setUser("sam", UserType.REVIEWER);

        new LogoutPresenter(authenticationViewModel, topBarViewModel).prepareSuccessView();
        authenticationViewModel.clearErrorMessage();

        assertNull(authenticationViewModel.getCurrentUser());
        assertEquals("You are logged out.", authenticationViewModel.getMessage());
        assertNull(topBarViewModel.getState().getUsername());
        assertNull(topBarViewModel.getState().getUserType());
    }
}
