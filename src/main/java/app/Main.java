package app;

import javax.swing.*;

/**
 * The entry point of the application.
 */
public class Main {

    /**
     * Builds and runs the application.
     *
     * @param args the command-line arguments (unused)
     */
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();

        // add additional builder method calls when use cases are implemented
        JFrame application = appBuilder
                .testDatabase()
                .addLoginView()
                .addSignUpView()
                .addMapView()
                .addDetailsView()
                .addReviewBrowserView()
                .addPostReviewView()
                .addAddMenuItemView()
                .addMapUseCase()
                .addAddMenuItemUseCase()
                .addLoginUseCase()
                .addSignUpUseCase()
                .addLogoutUseCase()
                .addReviewBrowserUseCase()
                .addPostReviewUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
