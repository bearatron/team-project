package data_access;

import entities.FoodTruck;
import entities.Location;
import org.junit.jupiter.api.Test;

import java.util.List;

public class GoogleReviewAPITest {
    @Test
    void lookAndSeeTest() {
        GoogleReviewAPI reviewAPI = new GoogleReviewAPI();
        var reviews = reviewAPI.getReviews(new FoodTruck("Robarts Library Toronto", new Location(1.0, 1.0), List.of(), List.of()));

        System.out.println(reviews);
    }
}
