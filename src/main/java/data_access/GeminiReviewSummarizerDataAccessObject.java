package data_access;

import io.github.cdimascio.dotenv.Dotenv;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import use_case.review_summary.ReviewSummarizerDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Summarizes reviews with the Gemini Interactions API. The API key is read from
 * {@code GEMINI_API_KEY} in the {@code .env} file in the working directory.
 */
public class GeminiReviewSummarizerDataAccessObject implements ReviewSummarizerDataAccessInterface {
    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/interactions";
    private static final String MODEL = "gemini-3.5-flash-lite";
    private static final int HTTP_OK = 200;
    private static final String LOG_PREFIX = "[Review summary] ";

    private final JsonMapper mapper = new JsonMapper();
    private final String apiKey;

    /**
     * Creates a summarizer that reads its API key from the {@code .env} file.
     */
    public GeminiReviewSummarizerDataAccessObject() {
        this.apiKey = Dotenv.configure().ignoreIfMissing().load().get("GEMINI_API_KEY");
    }

    @Override
    public String summarizeReviews(List<String> reviews) {
        // Without a key the request can't be built, so there's no summary
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println(LOG_PREFIX + "GEMINI_API_KEY not found. Looked for .env in "
                    + System.getProperty("user.dir"));
            return null;
        }

        final String basePrompt =
                "Generate a two sentence summary of these food reviews. "
                        + "Don't reference specific reviews, just give an overall impression. "
                        + "Each review is separated by two lines:\n\n";
        final StringBuilder promptBuilder = new StringBuilder(basePrompt);
        for (String review : reviews) {
            promptBuilder.append(review).append("\n\n");
        }

        final Map<String, String> objectBody = new HashMap<>();
        objectBody.put("model", MODEL);
        objectBody.put("input", promptBuilder.toString());

        try (HttpClient client = HttpClient.newHttpClient()) {
            final HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT))
                    .header("x-goog-api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(objectBody)))
                    .build();

            final HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            // If the request failed, there's no summary
            if (response.statusCode() != HTTP_OK) {
                System.err.println(LOG_PREFIX + "Gemini returned HTTP " + response.statusCode()
                        + ": " + response.body());
                return null;
            }

            final String summary = extractText(mapper.readTree(response.body()));
            if (summary.isBlank()) {
                System.err.println(LOG_PREFIX + "No text in Gemini's response: " + response.body());
                return null;
            }
            return summary;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return null;
        } catch (IOException | JacksonException error) {
            System.err.println(LOG_PREFIX + "Request failed: " + error);
            return null;
        }
    }

    /**
     * Returns the text of the model's output steps. The response lists the interaction's
     * steps in order, and a thinking step may come before the output, so the output is
     * found by its type rather than its position.
     *
     * @param responseJson the interaction returned by Gemini
     * @return the generated text, or the empty string if there is none
     */
    private static String extractText(JsonNode responseJson) {
        final StringBuilder text = new StringBuilder();
        final JsonNode steps = responseJson.path("steps");
        for (int i = 0; i < steps.size(); i++) {
            final JsonNode step = steps.path(i);
            if (!"model_output".equals(step.path("type").asString())) {
                continue;
            }
            final JsonNode content = step.path("content");
            for (int j = 0; j < content.size(); j++) {
                final JsonNode item = content.path(j);
                if ("text".equals(item.path("type").asString())) {
                    text.append(item.path("text").asString());
                }
            }
        }
        return text.toString().strip();
    }
}
