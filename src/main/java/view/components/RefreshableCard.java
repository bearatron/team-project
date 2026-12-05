package view.components;

/** A details card that reloads its content whenever the user switches to it. */
public interface RefreshableCard {
    /** Reloads current data before display. */
    void onShown();
}
