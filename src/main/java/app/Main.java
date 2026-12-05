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
                .addMapView()
                .addDetailsView()
                .addTopBarView()
                .addAddMenuItemView()
                .addMapUseCase()
                .addManageMenuView()
                .addManageMenuUseCases()
                .addEditTruckView()
                .addCuisineUseCases()
                .addAddMenuItemUseCase()
                .addSortReviewsView()
                .addSortReviewsUseCase()
                .addReplyToReviewView()
                .addReplyToReviewUseCase()
                .build();

        application.pack();
        application.setSize(1200, 700);
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}