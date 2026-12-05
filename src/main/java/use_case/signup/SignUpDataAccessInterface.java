package use_case.signup;

import entities.FoodTruck;
import entities.User;

import java.math.BigDecimal;

/** Persists an account and, for an owner, its initial truck registration. */
public interface SignUpDataAccessInterface {
    /**
     * Creates an account and optional owner truck as one storage operation.
     *
     * @param user account to create
     * @param password submitted password
     * @param truck initial owner truck, or {@code null} for a reviewer
     * @param minimumPrice owner's advertised minimum price, if any
     * @param maximumPrice owner's advertised maximum price, if any
     * @return {@code false} if the username is already taken
     */
    boolean createAccount(User user, String password, FoodTruck truck,
                          BigDecimal minimumPrice, BigDecimal maximumPrice);
}
