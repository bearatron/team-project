package data_access;

import entities.Category;
import entities.Review;
import entities.User;
import entities.UserType;
import use_case.post_review.PostReviewDataAccessInterface;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/** Stores review text and scores in a local properties file between launches. */
public class FileReviewDataAccessObject implements PostReviewDataAccessInterface {
    private final LocalPropertiesFile propertiesFile;

    /**
     * Creates review storage at the given path.
     *
     * @param path the local review file
     */
    public FileReviewDataAccessObject(Path path) {
        this.propertiesFile = new LocalPropertiesFile(path);
    }

    @Override
    public synchronized List<Review> findReviews(String truckName) {
        final Properties properties = propertiesFile.read();
        final int count = Integer.parseInt(properties.getProperty("review.count", "0"));
        final List<Review> reviews = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            final String prefix = reviewPrefix(index);
            if (decode(properties.getProperty(prefix + "truck", ""))
                    .equals(truckName)) {
                reviews.add(readReview(properties, prefix));
            }
        }
        return List.copyOf(reviews);
    }

    @Override
    public synchronized void saveReview(String truckName, Review review) {
        final Properties properties = propertiesFile.read();
        final int count = Integer.parseInt(properties.getProperty("review.count", "0"));
        final String prefix = reviewPrefix(count);
        properties.setProperty(prefix + "truck", encode(truckName));
        properties.setProperty(prefix + "author", encode(review.getAuthorName()));
        properties.setProperty(prefix + "textPresent", Boolean.toString(review.getText() != null));
        properties.setProperty(prefix + "text", encode(review.getText() == null ? "" : review.getText()));
        properties.setProperty(prefix + "posted", review.getTimePosted().toString());
        for (Category category : Category.values()) {
            properties.setProperty(prefix + category.name(),
                    Integer.toString(review.getRating(category)));
        }
        properties.setProperty("review.count", Integer.toString(count + 1));
        propertiesFile.write(properties);
    }

    @Override
    public synchronized void updateReview(String truckName, Review review) {
        final Properties properties = propertiesFile.read();
        final int count = Integer.parseInt(properties.getProperty("review.count", "0"));
        for (int index = 0; index < count; index++) {
            final String prefix = reviewPrefix(index);
            if (decode(properties.getProperty(prefix + "truck", "")).equals(truckName)
                    && decode(properties.getProperty(prefix + "author", ""))
                    .equals(review.getAuthorName())) {
                writeReview(properties, prefix, truckName, review);
                propertiesFile.write(properties);
                return;
            }
        }
        throw new IllegalArgumentException("No saved review exists for this reviewer and truck.");
    }

    /** Returns legacy file data grouped by truck so the application can migrate it once. */
    public synchronized Map<String, List<Review>> findAllReviews() {
        final Properties properties = propertiesFile.read();
        final int count = Integer.parseInt(properties.getProperty("review.count", "0"));
        final Map<String, List<Review>> result = new LinkedHashMap<>();
        for (int index = 0; index < count; index++) {
            final String prefix = reviewPrefix(index);
            final String truckName = decode(properties.getProperty(prefix + "truck", ""));
            result.computeIfAbsent(truckName, unused -> new ArrayList<>())
                    .add(readReview(properties, prefix));
        }
        result.replaceAll((unused, reviews) -> List.copyOf(reviews));
        return Map.copyOf(result);
    }

    private static void writeReview(Properties properties, String prefix, String truckName,
                                    Review review) {
        properties.setProperty(prefix + "truck", encode(truckName));
        properties.setProperty(prefix + "author", encode(review.getAuthorName()));
        properties.setProperty(prefix + "textPresent", Boolean.toString(review.getText() != null));
        properties.setProperty(prefix + "text", encode(review.getText() == null ? "" : review.getText()));
        properties.setProperty(prefix + "posted", review.getTimePosted().toString());
        for (Category category : Category.values()) {
            properties.setProperty(prefix + category.name(),
                    Integer.toString(review.getRating(category)));
        }
    }

    private static Review readReview(Properties properties, String prefix) {
        final EnumMap<Category, Integer> ratings = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            ratings.put(category, Integer.parseInt(properties.getProperty(prefix + category.name())));
        }
        final User author = new User(decode(properties.getProperty(prefix + "author")),
                UserType.REVIEWER);
        final String text = Boolean.parseBoolean(properties.getProperty(prefix + "textPresent"))
                ? decode(properties.getProperty(prefix + "text")) : null;
        final LocalDateTime posted = LocalDateTime.parse(properties.getProperty(prefix + "posted"));
        return Review.fromInApp(author, ratings, text, List.of(), posted);
    }

    private static String reviewPrefix(int index) {
        return "review." + index + ".";
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
