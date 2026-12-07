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
                .addLoginView()
                .addSignUpView()
                .addMapView()
                .addDetailsView()
                .addTopBarView()
                .addMapUseCase()
                .addLoginUseCase()
                .addBrowseTrucksView()
                .addBrowseTrucksUseCases()
                .addSignUpUseCase()
                .addLogoutUseCase()
                .addManageMenuView()
                .addManageMenuUseCases()
                .addEditTruckView()
                .addCuisineUseCases()
                .addLocationUseCases()
                .addSortReviewsView()
                .addSortReviewsUseCase()
                .addReviewSummaryView()
                .addReviewSummaryUseCase()
                .addPostReviewUseCase()
                .addReplyToReviewView()
                .addReplyToReviewUseCase()
                .build();

        application.pack();
        application.setSize(1200, 700);
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
