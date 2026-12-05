package data_access;

import entities.Category;
import entities.Review;
import entities.User;
import entities.UserType;
import use_case.post_review.PostReviewDataAccessInterface;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/** Persists in-app reviews, category scores, and photo bytes in SQLite. */
public class SqliteReviewDataAccessObject implements PostReviewDataAccessInterface {
    private final String url;

    /** Creates the review tables in the database at {@code databasePath}. */
    public SqliteReviewDataAccessObject(Path databasePath) {
        try {
            final Path parent = databasePath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            url = "jdbc:sqlite:" + databasePath.toAbsolutePath();
            createSchema();
        } catch (IOException | SQLException exception) {
            throw new IllegalStateException("Could not initialize the review database.", exception);
        }
    }

    @Override
    public synchronized List<Review> findReviews(String truckName) {
        final String sql = "SELECT id, author_name, review_text, posted_at FROM app_reviews "
                + "WHERE truck_name = ? ORDER BY posted_at DESC, id DESC";
        try (Connection connection = connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, truckName);
            try (ResultSet rows = statement.executeQuery()) {
                final List<Review> reviews = new ArrayList<>();
                while (rows.next()) {
                    final long reviewId = rows.getLong("id");
                    reviews.add(Review.fromInApp(
                            new User(rows.getString("author_name"), UserType.REVIEWER),
                            readRatings(connection, reviewId), rows.getString("review_text"),
                            readPhotos(connection, reviewId),
                            LocalDateTime.parse(rows.getString("posted_at"))));
                }
                return List.copyOf(reviews);
            }
        } catch (SQLException | IOException exception) {
            throw new IllegalStateException("Could not load reviews from SQLite.", exception);
        }
    }

    @Override
    public synchronized void saveReview(String truckName, Review review) {
        writeTransaction(connection -> {
            final String sql = "INSERT INTO app_reviews "
                    + "(truck_name, author_name, review_text, posted_at) VALUES (?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, truckName);
                statement.setString(2, review.getAuthorName());
                statement.setString(3, review.getText());
                statement.setString(4, review.getTimePosted().toString());
                statement.executeUpdate();
            }
            final long reviewId = lastInsertedId(connection);
            writeRatings(connection, reviewId, review.getRatings());
            writePhotos(connection, reviewId, review.getPhotos());
        });
    }

    @Override
    public synchronized void updateReview(String truckName, Review review) {
        writeTransaction(connection -> {
            final String update = "UPDATE app_reviews SET review_text = ? "
                    + "WHERE truck_name = ? AND author_name = ?";
            try (PreparedStatement statement = connection.prepareStatement(update)) {
                statement.setString(1, review.getText());
                statement.setString(2, truckName);
                statement.setString(3, review.getAuthorName());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("The review to edit was not found.");
                }
            }
            final long reviewId = findReviewId(connection, truckName, review.getAuthorName());
            deleteChildren(connection, reviewId);
            writeRatings(connection, reviewId, review.getRatings());
            writePhotos(connection, reviewId, review.getPhotos());
        });
    }

    /** Imports legacy file reviews once; the unique author/truck key makes retries safe. */
    public synchronized void importLegacyReviews(Map<String, List<Review>> legacyReviews) {
        for (Map.Entry<String, List<Review>> truckReviews : legacyReviews.entrySet()) {
            for (Review review : truckReviews.getValue()) {
                final boolean alreadySaved = findReviews(truckReviews.getKey()).stream()
                        .anyMatch(saved -> saved.isAuthoredBy(review.getAuthor()));
                if (!alreadySaved) {
                    saveReview(truckReviews.getKey(), review);
                }
            }
        }
    }

    private void createSchema() throws SQLException {
        try (Connection connection = connect();
                var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS app_reviews ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "truck_name TEXT NOT NULL, author_name TEXT NOT NULL, "
                    + "review_text TEXT, posted_at TEXT NOT NULL, "
                    + "UNIQUE (truck_name, author_name))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS app_review_ratings ("
                    + "review_id INTEGER NOT NULL REFERENCES app_reviews(id) ON DELETE CASCADE, "
                    + "category TEXT NOT NULL, rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5), "
                    + "PRIMARY KEY (review_id, category))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS app_review_photos ("
                    + "review_id INTEGER NOT NULL REFERENCES app_reviews(id) ON DELETE CASCADE, "
                    + "position INTEGER NOT NULL, image_data BLOB NOT NULL, "
                    + "PRIMARY KEY (review_id, position))");
        }
    }

    private Connection connect() throws SQLException {
        final Connection connection = DriverManager.getConnection(url);
        try (var statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    private static Map<Category, Integer> readRatings(Connection connection, long reviewId)
            throws SQLException {
        final EnumMap<Category, Integer> ratings = new EnumMap<>(Category.class);
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT category, rating FROM app_review_ratings WHERE review_id = ?")) {
            statement.setLong(1, reviewId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    ratings.put(Category.valueOf(rows.getString("category")),
                            rows.getInt("rating"));
                }
            }
        }
        return ratings;
    }

    private static List<Image> readPhotos(Connection connection, long reviewId)
            throws SQLException, IOException {
        final List<Image> photos = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT image_data FROM app_review_photos WHERE review_id = ? ORDER BY position")) {
            statement.setLong(1, reviewId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    final byte[] bytes = rows.getBytes("image_data");
                    final BufferedImage photo = ImageIO.read(new ByteArrayInputStream(bytes));
                    if (photo == null) {
                        throw new IOException("A stored review image could not be decoded.");
                    }
                    photos.add(photo);
                }
            }
        }
        return List.copyOf(photos);
    }

    private static void writeRatings(Connection connection, long reviewId,
                                     Map<Category, Integer> ratings) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO app_review_ratings (review_id, category, rating) VALUES (?, ?, ?)")) {
            for (Map.Entry<Category, Integer> rating : ratings.entrySet()) {
                statement.setLong(1, reviewId);
                statement.setString(2, rating.getKey().name());
                statement.setInt(3, rating.getValue());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void writePhotos(Connection connection, long reviewId, List<Image> photos)
            throws SQLException, IOException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO app_review_photos (review_id, position, image_data) VALUES (?, ?, ?)")) {
            for (int index = 0; index < photos.size(); index++) {
                statement.setLong(1, reviewId);
                statement.setInt(2, index);
                statement.setBytes(3, encodePng(photos.get(index)));
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static byte[] encodePng(Image image) throws IOException {
        final BufferedImage bufferedImage;
        if (image instanceof BufferedImage existing) {
            bufferedImage = existing;
        } else {
            bufferedImage = new BufferedImage(image.getWidth(null), image.getHeight(null),
                    BufferedImage.TYPE_INT_ARGB);
            final Graphics2D graphics = bufferedImage.createGraphics();
            try {
                graphics.drawImage(image, 0, 0, null);
            } finally {
                graphics.dispose();
            }
        }
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (!ImageIO.write(bufferedImage, "png", output)) {
                throw new IOException("PNG encoding is unavailable.");
            }
            return output.toByteArray();
        }
    }

    private static long lastInsertedId(Connection connection) throws SQLException {
        try (var statement = connection.createStatement();
                ResultSet row = statement.executeQuery("SELECT last_insert_rowid()")) {
            if (!row.next()) {
                throw new SQLException("SQLite did not return the inserted review id.");
            }
            return row.getLong(1);
        }
    }

    private static long findReviewId(Connection connection, String truckName, String authorName)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM app_reviews WHERE truck_name = ? AND author_name = ?")) {
            statement.setString(1, truckName);
            statement.setString(2, authorName);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) {
                    throw new SQLException("The review to edit was not found.");
                }
                return row.getLong("id");
            }
        }
    }

    private static void deleteChildren(Connection connection, long reviewId) throws SQLException {
        for (String table : List.of("app_review_ratings", "app_review_photos")) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM " + table + " WHERE review_id = ?")) {
                statement.setLong(1, reviewId);
                statement.executeUpdate();
            }
        }
    }

    private void writeTransaction(SqlTransaction transaction) {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                transaction.execute(connection);
                connection.commit();
            } catch (SQLException | IOException exception) {
                connection.rollback();
                throw new IllegalStateException("Could not save the review to SQLite.", exception);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not save the review to SQLite.", exception);
        }
    }

    @FunctionalInterface
    private interface SqlTransaction {
        void execute(Connection connection) throws SQLException, IOException;
    }
}
