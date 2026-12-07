package data_access;

import entities.Category;
import entities.FoodTruck;
import entities.Review;
import io.github.cdimascio.dotenv.Dotenv;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * Class for getting food reviews from Google.
 */
public class GoogleReviewAPI implements OutSideReviewSource {
    JsonMapper mapper = new JsonMapper();

    Dotenv dotenv = Dotenv.load();
    String apiKey = dotenv.get("PLACES_API_KEY");

    @Override
    public Set<Review> getReviews(FoodTruck truck) {
        Map<String, Object> objectBody = new HashMap<>();
        objectBody.put("textQuery", truck.getName());
        objectBody.put("pageSize", 1);
        String requestBody = mapper.writeValueAsString(objectBody);

        try (HttpClient client = HttpClient.newHttpClient();) {

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://places.googleapis.com/v1/places:searchText"))
                    .header("x-goog-api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .header("X-Goog-FieldMask", "places.displayName,places.rating,places.reviews")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                JsonNode responseJson = mapper.readTree(response.body());

                // If the request failed return nothing
                if (response.statusCode() != 200) {
                    return null;
                }

                JsonNode reviewNodes = responseJson.path("places")
                        .path(0)
                        .path("reviews");


                Set<Review> reviews = new HashSet<>();
                for (JsonNode reviewNode : reviewNodes) {
                    String username = reviewNode
                            .path("authorAttribution")
                            .path("displayName")
                            .asString();

                    int overAllRating = reviewNode.path("rating").asInt();
                    Map<Category, Integer> ratings = new HashMap<>();
                    ratings.put(Category.OVERALL, overAllRating);

                    String review = reviewNode
                            .path("text")
                            .path("text")
                            .asString();

                    String publishTime = reviewNode.path("publishTime").asString();

                    Instant instant = Instant.parse(publishTime);
                    LocalDateTime timedPosted = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());

                    reviews.add(Review.fromGoogleMaps(username, ratings, review, List.of(), timedPosted));
                }

                return reviews;
            } catch (InterruptedException | IOException error) {
                return null;
            }
        }
    }
}
