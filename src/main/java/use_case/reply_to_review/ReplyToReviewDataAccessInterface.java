package use_case.reply_to_review;

import entities.FoodTruck;
import entities.User;

/**
 * Gives the reply-to-review use case access to users, trucks and reviews.
 */

public interface ReplyToReviewDataAccessInterface {
    /**
     * Finds a user by username.
     *
     * @param username the user's username
     * @return the user, or {@code null} if there is none
     */
    User getUser(String username);

    /**
     * Finds a truck by its name.
     *
     * @param truckName the truck's name
     * @return the truck, or {@code null} if there is none
     */
    FoodTruck getTruckByName(String truckName);

    /**
     * Finds the truck registered to an owner.
     *
     * @param username the owner's username
     * @return the owner's truck, or {@code null} if the owner has none
     */
    FoodTruck getTruckByOwner(String username);

    /**
     * Saves a truck, including any new reply on its reviews.
     *
     * @param truck the truck to save
     */
    void save(FoodTruck truck);
}
