package use_case.logout;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryCurrentUserDataAccessObject;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.Test;

class LogoutInteractorTest {
    @Test
    void clearsTheCurrentSession() {
        final InMemoryCurrentUserDataAccessObject session =
                new InMemoryCurrentUserDataAccessObject();
        session.setCurrentUser(new User("sam", UserType.REVIEWER));
        final RecordingPresenter presenter = new RecordingPresenter();

        new LogoutInteractor(session, presenter).execute();

        assertNull(session.getCurrentUser());
        assertTrue(presenter.called);
    }

    private static final class RecordingPresenter implements LogoutOutputBoundary {
        private boolean called;

        @Override
        public void prepareSuccessView() {
            called = true;
        }
    }
}
