package data_access;

import entities.FoodTruck;
import entities.User;
import org.apache.commons.lang3.tuple.Pair;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * An in-memory stand-in for the database, for testing classes that only use
 * {@link FoodTruckStorage} and {@link UserStorage}. Names are matched
 * case-insensitively, like the real schema.
 */
class InMemoryStorage implements FoodTruckStorage, UserStorage {
    private final Map<String, Pair<FoodTruck, User>> trucks = new HashMap<>();
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, String> passwords = new HashMap<>();

    /** How many times {@link #saveFoodTruck} stored a truck. */
    int saveCount;

    /**
     * Stores a truck-owner pair directly, skipping the checks in {@link #saveFoodTruck}.
     * Lets tests set up entries the real storage would not normally return.
     *
     * @param key the name to store it under
     * @param pair the pair to store; either side may be null
     */
    void putRaw(String key, Pair<FoodTruck, User> pair) {
        trucks.put(key.toLowerCase(Locale.ROOT), pair);
    }

    @Override
    public boolean saveFoodTruck(FoodTruck truck, User owner) {
        if (!users.containsKey(owner.getUserName().toLowerCase(Locale.ROOT))) {
            return false;
        }
        saveCount++;
        trucks.put(truck.getName().toLowerCase(Locale.ROOT), Pair.of(truck, owner));
        return true;
    }

    @Override
    public void deleteFoodTruck(FoodTruck truck) {
        trucks.remove(truck.getName().toLowerCase(Locale.ROOT));
    }

    @Override
    public FoodTruck loadFoodTruck(String name) {
        final Pair<FoodTruck, User> pair = trucks.get(name.toLowerCase(Locale.ROOT));
        return pair == null ? null : pair.getLeft();
    }

    @Override
    public Set<Pair<FoodTruck, User>> loadAllTrucks() {
        return new HashSet<>(trucks.values());
    }

    @Override
    public FoodTruck getTruckByOwner(User owner) {
        for (Pair<FoodTruck, User> pair : trucks.values()) {
            if (pair.getRight() != null
                    && pair.getRight().getUserName().equalsIgnoreCase(owner.getUserName())) {
                return pair.getLeft();
            }
        }
        return null;
    }

    @Override
    public boolean newUser(User user, String password) {
        final String key = user.getUserName().toLowerCase(Locale.ROOT);
        if (users.containsKey(key)) {
            return false;
        }
        users.put(key, user);
        passwords.put(key, password);
        return true;
    }

    @Override
    public User loadUser(String username) {
        return users.get(username.toLowerCase(Locale.ROOT));
    }

    @Override
    public boolean checkPassword(String username, String password) {
        return password.equals(passwords.get(username.toLowerCase(Locale.ROOT)));
    }
}
