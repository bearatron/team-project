package entities;

import java.awt.Image;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Represents a FoodTruck on the UofT campus.
 */
public class FoodTruck {
    private final String name;
    private Location location;
    private final List<String> cuisineType;
    private final List<Image> photos;
    private final List<MenuItem> menu = new ArrayList<>();
    private final List<Review> reviews = new ArrayList<>();

    /**
     * Creates a new FoodTruck with the given name, location, cuisine, and
     * optional photos to be uploaded.
     *
     * @param name The name of the FoodTruck.
     * @param location The location of the FoodTruck.
     * @param cuisineType The type of cuisine of the FoodTruck.
     * @param photos List of optional images related to the FoodTruck.
     */
    public FoodTruck(String name,
                     Location location,
                     List<String> cuisineType,
                     List<Image> photos) {
        this.name = name;
        this.location = location;
        this.cuisineType = new ArrayList<>(cuisineType);
        this.photos = new ArrayList<>(photos);
    }

    /**
     * Add a MenuItem to the given menu of a FoodTruck.
     *
     * @param item the menu item to add
     */
    public void addItem(MenuItem item) {
        menu.add(item);
    }

    /**
     * Add a review from a user to a given FoodTruck.
     *
     * @param review the review to add
     */
    public void addReview(Review review) {
        reviews.add(review);
    }

    /**
     * Returns the range of prices across all items on the FoodTruck's menu.
     *
     * @return a PriceRange of the highest and lowest prices on the menu,
     *      or null, if there is no menu.
     */
    public PriceRange getPriceRange() {
        if (menu.isEmpty()) {
            return null;
        }
        BigDecimal min = menu.stream().map(MenuItem::getPrice)
                .min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal max = menu.stream().map(MenuItem::getPrice)
                .max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        return new PriceRange(min, max);
    }

    /**
     * Returns the name of a FoodTruck.
     *
     * @return the name of the FoodTruck.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the location of the FoodTruck.
     *
     * @return the location of the FoodTruck.
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Updates this food truck's location.
     *
     * @param newLocation the new location
     */
    public void updateLocation(Location newLocation) {
        this.location = newLocation;
    }

    /**
     * Returns the CuisineType of the FoodTruck.
     *
     * @return the CuisineType of the FoodTruck.
     */
    public List<String> getCuisineType() {
        return cuisineType;
    }

    /**
     * Returns the list of images related to a FoodTruck.
     *
     * @return the name of the FoodTruck.
     */
    public List<Image> getPhotos() {
        return photos;
    }

    /**
     * Returns the reviews of a FoodTruck.
     *
     * @return the reviews of the FoodTruck.
     */
    public List<Review> getReviews() {
        return reviews;
    }

    /**
     * Returns whether the given user has already posted a review of this
     * food truck in the app.
     *
     * @param user the user to check
     * @return true if one of this truck's reviews was written by the user
     */
    public boolean hasReviewBy(User user) {
        for (Review review : reviews) {
            if (review.isAuthoredBy(user)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns whether a review imported from Google Maps is already on this
     * food truck. Imported reviews match when they have the same author name
     * and posting time.
     *
     * @param authorDisplayName the name shown on the Google Maps review
     * @param timePosted when the review was posted on Google Maps
     * @return true if that review has already been imported
     */
    public boolean hasImportedReview(String authorDisplayName, LocalDateTime timePosted) {
        for (Review review : reviews) {
            if (review.isImported()
                    && review.getAuthorName().equals(authorDisplayName)
                    && review.getTimePosted().equals(timePosted)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns whether this food truck's menu has an item with the given name.
     * Names are compared case-insensitively.
     *
     * @param name the item name to look for
     * @return true if an item with that name is on the menu
     */
    public boolean hasMenuItem(String name) {
        for (MenuItem item : menu) {
            if (item.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds a menu item to this food truck's menu.
     *
     * @param item the menu item to add
     * @throws IllegalArgumentException if item is null or an item with the
     *     same name is already on the menu
     */
    public void addMenuItem(MenuItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Menu item cannot be null");
        }
        if (hasMenuItem(item.getName())) {
            throw new IllegalArgumentException(
                    "Menu item already exists: " + item.getName());
        }
        menu.add(item);
    }

    /**
     * Returns a read-only view of this food truck's menu.
     *
     * @return the menu items
     */
    public List<MenuItem> getMenu() {
        return Collections.unmodifiableList(menu);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        FoodTruck foodTruck = (FoodTruck) o;
        return Objects.equals(name, foodTruck.name)
                && Objects.equals(location, foodTruck.location)
                && Objects.equals(cuisineType, foodTruck.cuisineType)
                && Objects.equals(photos, foodTruck.photos)
                && Objects.equals(menu, foodTruck.menu)
                && Objects.equals(reviews, foodTruck.reviews);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, location, cuisineType, photos, menu, reviews);
    }
}
