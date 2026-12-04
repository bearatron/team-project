package app;

import data_access.InMemoryCurrentUserDataAccessObject;
import data_access.InMemoryReviewDataAccessObject;
import entities.FoodTruck;
import entities.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * TEMPORARY TEST UI (part of ReviewTestApp; not meant to be merged as-is).
 *
 * <p>Who the tester is "logged in" as and which
 * truck is selected, shared by every card in the details pane.
 *
 * <p>The Log in use case belongs to a teammate, so this stands in for it.
 */
final class TestSession {

    final InMemoryReviewDataAccessObject dataAccess = new InMemoryReviewDataAccessObject();

    /** Holds the user the tester is "logged in" as, like Ethan's current user DAO. */
    final InMemoryCurrentUserDataAccessObject currentUser =
            new InMemoryCurrentUserDataAccessObject();

    private final Map<String, User> usersByName = new HashMap<>();

    /** Truck names by the id used in Ethan's locations.csv and map. */
    final Map<String, String> truckNameById = new LinkedHashMap<>();

    /** The owner's username for each truck name that has an owner. */
    final Map<String, String> ownerByTruckName = new LinkedHashMap<>();

    private final List<Runnable> listeners = new ArrayList<>();
    private String username = "alice";
    private String selectedTruckId;

    String getUsername() {
        return username;
    }

    void setUsername(String username) {
        this.username = username;
        currentUser.setCurrentUser(usersByName.get(username));
        notifyListeners();
    }

    /**
     * Adds a user the tester can log in as.
     *
     * @param user the user to add
     */
    void addUser(User user) {
        usersByName.put(user.getUserName(), user);
        if (user.getUserName().equals(username)) {
            currentUser.setCurrentUser(user);
        }
    }

    String getSelectedTruckId() {
        return selectedTruckId;
    }

    void setSelectedTruckId(String truckId) {
        this.selectedTruckId = truckId;
        notifyListeners();
    }

    /** The selected truck's name, or null if none is selected. */
    String selectedTruckName() {
        return selectedTruckId == null ? null : truckNameById.get(selectedTruckId);
    }

    /** The selected truck, or null if none is selected. */
    FoodTruck selectedTruck() {
        final String name = selectedTruckName();
        return name == null ? null : dataAccess.getTruck(name);
    }

    /** Whether the current user owns the selected truck. */
    boolean ownsSelectedTruck() {
        final String name = selectedTruckName();
        return name != null && username.equals(ownerByTruckName.get(name));
    }

    /**
     * Registers code to run whenever the user or the selected truck changes.
     *
     * @param listener the code to run
     */
    void addListener(Runnable listener) {
        listeners.add(listener);
    }

    private void notifyListeners() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }
}
