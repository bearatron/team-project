package data_access;

import entities.Review;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Review Summary via gemini.
 */
public class ReviewSummarizer implements SummarizeReviews {

    JsonMapper mapper = new JsonMapper();
    String apiKey = System.getenv("GEMINI_API_KEY");

    @Override
    public String summarizeReviews(Set<String> reviews) {
        String basePrompt =
                "Generate a two sentence summary of these food reviews,"
                        + " don't reference specific reviews just give an overall impression,"
                        + " just, each review is separated by two lines.:\n\n";
        StringBuilder promptBuilder = new StringBuilder(basePrompt);
        for (String review : reviews) {
            promptBuilder.append(review).append("\n\n");
        }
        String prompt = promptBuilder.toString();

        Map<String, String> objectBody = new HashMap<>();
        objectBody.put("model", "gemini-4-hydrogen");
        objectBody.put("input", prompt);
        String requestBody = mapper.writeValueAsString(objectBody);

        try (HttpClient client = HttpClient.newHttpClient();) {

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/interactions"))
                    .header("x-goog-api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                JsonNode responseJson = mapper.readTree(response.body());

                // If the request failed return nothing
                if (response.statusCode() != 200) {
                    return null;
                }

                return responseJson.path("steps")
                        .path(1)
                        .path("content")
                        .path(0)
                        .path("text")
                        .asString();

            } catch (InterruptedException | IOException error) {
                throw new RuntimeException("Failed to communicate with google-gemini API", error);
            }
        }
    }
}
