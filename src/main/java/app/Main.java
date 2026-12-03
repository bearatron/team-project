package app;

import javax.swing.JFrame;

/**
 * The entry point of the application.
 */
public final class Main {

    private Main() {
    }

    /**
     * Builds and runs the application.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        final AppBuilder appBuilder = new AppBuilder();
        final JFrame application = appBuilder
                .addAddMenuItemView()
                .addAddMenuItemUseCase()
                .addRemoveMenuItemView()
                .addRemoveMenuItemUseCase()
                .addRemoveMenuItemUseCase()
                .addManageMenuView()
                .addManageMenuUseCases()
                .build();

        application.pack();
        application.setVisible(true);
    }
}
