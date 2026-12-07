package data_access;

import data_access.DatabaseSeeder.SeedFiles;
import entities.Category;
import entities.FoodTruck;
import entities.Location;
import entities.MenuItem;
import entities.Review;
import entities.User;
import entities.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseSeederTest {
    private static final String VALID = "/seed/valid/";
    private static final String VARIANTS = "/seed/variants/";
    private static final SeedFiles VALID_FILES = SeedFiles.inDirectory(VALID);

    private InMemoryStorage storage;

    @BeforeEach
    void setUp() {
        storage = new InMemoryStorage();
    }

    private DatabaseSeeder seederFor(SeedFiles files) {
        return new DatabaseSeeder(storage, storage, files);
    }

    private DatabaseSeeder validSeeder() {
        return seederFor(VALID_FILES);
    }

    /** The valid files with only the trucks CSV replaced, and no menus, reviews or replies. */
    private static SeedFiles withTrucks(String file) {
        return new SeedFiles(VALID_FILES.users(), VARIANTS + file,
                VARIANTS + "empty_menu_items.csv", VARIANTS + "empty_reviews.csv",
                VARIANTS + "empty_replies.csv");
    }

    private static SeedFiles withMenuItems(String file) {
        return new SeedFiles(VALID_FILES.users(), VALID_FILES.foodTrucks(), VARIANTS + file,
                VALID_FILES.reviews(), VALID_FILES.replies());
    }

    private static SeedFiles withReviews(String file) {
        return new SeedFiles(VALID_FILES.users(), VALID_FILES.foodTrucks(),
                VALID_FILES.menuItems(), VARIANTS + file, VARIANTS + "empty_replies.csv");
    }

    private static SeedFiles withReplies(String file) {
        return new SeedFiles(VALID_FILES.users(), VALID_FILES.foodTrucks(),
                VALID_FILES.menuItems(), VALID_FILES.reviews(), VARIANTS + file);
    }

    private static IllegalStateException seedFails(DatabaseSeeder seeder) {
        return assertThrows(IllegalStateException.class, seeder::seed);
    }

    private Review reviewBy(String truckName, String authorName) {
        return storage.loadFoodTruck(truckName).getReviews().stream()
                .filter(review -> review.getAuthorName().equals(authorName))
                .findFirst()
                .orElseThrow();
    }

    // ----- SeedFiles -----

    @Test
    void inDirectoryUsesTheStandardFileNames() {
        final SeedFiles files = SeedFiles.inDirectory("/seed_data");

        assertEquals("/seed_data/users.csv", files.users());
        assertEquals("/seed_data/food_trucks.csv", files.foodTrucks());
        assertEquals("/seed_data/menu_items.csv", files.menuItems());
        assertEquals("/seed_data/reviews.csv", files.reviews());
        assertEquals("/seed_data/replies.csv", files.replies());
    }

    @Test
    void theAppsSeedDataIsValid() {
        seederFor(SeedFiles.inDirectory("/seed_data/")).seed();

        assertFalse(storage.loadAllTrucks().isEmpty());
    }

    @Test
    void theAppsSeedDataRoundTripsThroughSqlite(@TempDir Path directory) {
        final DataBase database = new DataBase(directory.resolve("seed.db").toString());
        database.initialize();
        final DatabaseSeeder seeder = new DatabaseSeeder(database, database,
                SeedFiles.inDirectory("/seed_data/"));

        seeder.seed();
        seeder.seed();

        assertEquals(8, database.loadAllTrucks().size());
        final FoodTruck truck = database.loadFoodTruck("The Blue Truck");
        assertEquals(4, truck.getMenu().size());
        assertEquals(3, truck.getReviews().size());
        final Review reviewWithReply = truck.getReviews().stream()
                .filter(review -> review.getAuthorName().equals("bob"))
                .findFirst()
                .orElseThrow();
        assertEquals(Category.values().length, reviewWithReply.getRatings().size());
        assertNotNull(reviewWithReply.getReply());
        assertTrue(database.checkPassword("alice", "password"));
    }

    // ----- users -----

    @Test
    void seedSavesEveryUserWithTheirType() {
        validSeeder().seed();

        assertEquals(UserType.OWNER, storage.loadUser("blue_owner").getUserType());
        assertEquals(UserType.REVIEWER, storage.loadUser("alice").getUserType());
        // user types are read case-insensitively
        assertEquals(UserType.REVIEWER, storage.loadUser("bob").getUserType());
        assertTrue(storage.checkPassword("alice", "password"));
    }

    @Test
    void seedDoesNotReplaceAnExistingUser() {
        storage.newUser(new User("alice", UserType.REVIEWER), "secret");

        validSeeder().seed();

        assertTrue(storage.checkPassword("alice", "secret"));
    }

    // ----- food trucks -----

    @Test
    void seedSavesEveryTruckInTheCsv() {
        validSeeder().seed();

        assertEquals(2, storage.loadAllTrucks().size());
        assertNotNull(storage.loadFoodTruck("The Blue Truck"));
        assertNotNull(storage.loadFoodTruck("Furusato"));
    }

    @Test
    void seedReadsLocationAndCuisines() {
        validSeeder().seed();

        final FoodTruck truck = storage.loadFoodTruck("The Blue Truck");
        assertEquals(43.66063, truck.getLocation().getLatitude());
        assertEquals(-79.39705, truck.getLocation().getLongitude());
        assertEquals(List.of("Canadian", "Fast Food"), truck.getCuisineType());
    }

    @Test
    void emptyCuisinesGiveEmptyList() {
        validSeeder().seed();

        assertTrue(storage.loadFoodTruck("Furusato").getCuisineType().isEmpty());
    }

    @Test
    void seedGivesEachTruckToItsOwner() {
        validSeeder().seed();

        final User owner = storage.loadUser("blue_owner");
        assertEquals("The Blue Truck", storage.getTruckByOwner(owner).getName());
    }

    @Test
    void seedingTwiceDoesNotSaveAgain() {
        final DatabaseSeeder seeder = validSeeder();
        seeder.seed();
        seeder.seed();

        assertEquals(2, storage.saveCount);
        assertEquals(2, storage.loadAllTrucks().size());
        assertEquals(2, storage.loadFoodTruck("The Blue Truck").getMenu().size());
        assertEquals(2, storage.loadFoodTruck("The Blue Truck").getReviews().size());
    }

    @Test
    void seedDoesNotOverwriteAStoredTruckOrAddToIt() {
        final User owner = new User("blue_owner", UserType.OWNER);
        storage.newUser(owner, "pw");
        final FoodTruck stored = new FoodTruck("The Blue Truck",
                new Location(0, 0), List.of("Thai"), List.of());
        stored.addMenuItem(new MenuItem("Pad Thai", "Noodles", new BigDecimal("12.00")));
        storage.saveFoodTruck(stored, owner);

        validSeeder().seed();

        final FoodTruck truck = storage.loadFoodTruck("The Blue Truck");
        assertEquals(List.of("Thai"), truck.getCuisineType());
        assertEquals(1, truck.getMenu().size());
        assertTrue(truck.getReviews().isEmpty());
        // trucks that were not stored are still seeded in full
        assertEquals(1, storage.loadFoodTruck("Furusato").getReviews().size());
    }

    @Test
    void columnsCanBeInAnyOrder() {
        seederFor(withTrucks("trucks_reordered.csv")).seed();

        final FoodTruck truck = storage.loadFoodTruck("The Blue Truck");
        assertNotNull(truck);
        assertEquals(43.66063, truck.getLocation().getLatitude());
        assertEquals(List.of("Canadian"), truck.getCuisineType());
    }

    @Test
    void missingResourceThrows() {
        final DatabaseSeeder seeder = seederFor(withTrucks("does_not_exist.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("does_not_exist.csv"));
    }

    @Test
    void missingColumnThrows() {
        final DatabaseSeeder seeder = seederFor(withTrucks("trucks_missing_column.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("'owner'"));
    }

    @Test
    void invalidNumberThrowsWithLineNumber() {
        final DatabaseSeeder seeder = seederFor(withTrucks("trucks_bad_number.csv"));

        final IllegalStateException error = seedFails(seeder);
        assertTrue(error.getMessage().contains("line 3"));
        assertTrue(error.getMessage().contains("'latitude'"));
    }

    @Test
    void wrongNumberOfValuesThrowsWithLineNumber() {
        final DatabaseSeeder seeder = seederFor(withTrucks("trucks_wrong_value_count.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("line 2"));
    }

    @Test
    void ownerWhoIsAReviewerThrows() {
        final DatabaseSeeder seeder = seederFor(withTrucks("trucks_owner_is_reviewer.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("'alice'"));
    }

    @Test
    void unknownOwnerThrows() {
        final DatabaseSeeder seeder = seederFor(withTrucks("trucks_unknown_owner.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("'nobody'"));
    }

    @Test
    void duplicateTruckThrows() {
        final DatabaseSeeder seeder = seederFor(withTrucks("trucks_duplicate.csv"));

        final IllegalStateException error = seedFails(seeder);
        assertTrue(error.getMessage().contains("line 3"));
        assertTrue(storage.loadAllTrucks().isEmpty());
    }

    // ----- menu items -----

    @Test
    void seedAddsMenuItemsToTheirTruck() {
        validSeeder().seed();

        final FoodTruck truck = storage.loadFoodTruck("The Blue Truck");
        assertEquals(2, truck.getMenu().size());
        final MenuItem poutine = truck.getMenuItem("Poutine");
        assertEquals("The \"classic\", with gravy", poutine.getDescription());
        assertEquals(0, new BigDecimal("8.50").compareTo(poutine.getPrice()));
        assertEquals(1, storage.loadFoodTruck("Furusato").getMenu().size());
    }

    @Test
    void blankDescriptionIsEmptyString() {
        validSeeder().seed();

        assertEquals("", storage.loadFoodTruck("The Blue Truck").getMenuItem("Hot Dog").getDescription());
    }

    @Test
    void menuItemForUnknownTruckThrows() {
        final DatabaseSeeder seeder = seederFor(withMenuItems("menu_unknown_truck.csv"));

        final IllegalStateException error = seedFails(seeder);
        assertTrue(error.getMessage().contains("line 3"));
        assertTrue(error.getMessage().contains("'The Green Truck'"));
        assertTrue(storage.loadAllTrucks().isEmpty());
    }

    @Test
    void invalidPriceThrows() {
        final DatabaseSeeder seeder = seederFor(withMenuItems("menu_bad_price.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("'price'"));
    }

    @Test
    void priceWithTooManyDecimalsThrowsWithLineNumber() {
        final DatabaseSeeder seeder = seederFor(withMenuItems("menu_too_many_decimals.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("line 2"));
    }

    // ----- reviews -----

    @Test
    void seedAddsInAppReviewsWithEveryRating() {
        validSeeder().seed();

        final Review review = reviewBy("The Blue Truck", "alice");
        assertFalse(review.isImported());
        assertEquals(storage.loadUser("alice"), review.getAuthor());
        assertEquals(Map.of(Category.OVERALL, 4, Category.SERVICE, 5,
                Category.FOOD_QUALITY, 3, Category.VALUE_FOR_MONEY, 2), review.getRatings());
        assertEquals("Great poutine, fast service.", review.getText());
        assertEquals(LocalDateTime.of(2026, 11, 3, 12, 15), review.getTimePosted());
    }

    @Test
    void seedAddsGoogleMapsReviewsWithOnlyTheirRatings() {
        validSeeder().seed();

        final Review review = reviewBy("The Blue Truck", "Sam P.");
        assertTrue(review.isImported());
        assertEquals(Map.of(Category.OVERALL, 5), review.getRatings());
        assertNull(review.getText());
    }

    @Test
    void reviewsGoToTheirOwnTruck() {
        validSeeder().seed();

        final List<String> authors = storage.loadFoodTruck("Furusato").getReviews().stream()
                .map(Review::getAuthorName)
                .sorted(Comparator.naturalOrder())
                .toList();
        assertEquals(List.of("bob"), authors);
    }

    @Test
    void unclosedQuoteThrowsWithLineNumber() {
        final DatabaseSeeder seeder = seederFor(withReviews("reviews_unclosed_quote.csv"));

        final IllegalStateException error = seedFails(seeder);
        assertTrue(error.getMessage().contains("line 2"));
        assertTrue(error.getMessage().contains("closing quote"));
    }

    @Test
    void textAfterClosingQuoteThrowsWithLineNumber() {
        final DatabaseSeeder seeder = seederFor(withReviews("reviews_text_after_quote.csv"));

        final IllegalStateException error = seedFails(seeder);
        assertTrue(error.getMessage().contains("line 2"));
        assertTrue(error.getMessage().contains("after a closing quote"));
    }

    @Test
    void reviewByUnknownAuthorThrows() {
        final DatabaseSeeder seeder = seederFor(withReviews("reviews_unknown_author.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("'nobody'"));
    }

    @Test
    void inAppReviewMissingARatingThrowsWithLineNumber() {
        final DatabaseSeeder seeder = seederFor(withReviews("reviews_missing_rating.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("line 2"));
    }

    @Test
    void scoreOutOfRangeThrows() {
        final DatabaseSeeder seeder = seederFor(withReviews("reviews_score_out_of_range.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("line 2"));
    }

    @Test
    void unknownSourceThrows() {
        final DatabaseSeeder seeder = seederFor(withReviews("reviews_bad_source.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("'source'"));
    }

    @Test
    void invalidTimeThrows() {
        final DatabaseSeeder seeder = seederFor(withReviews("reviews_bad_time.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("'time_posted'"));
    }

    @Test
    void duplicateReviewIdThrows() {
        final DatabaseSeeder seeder = seederFor(withReviews("reviews_duplicate_id.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("line 3"));
    }

    // ----- replies -----

    @Test
    void seedSetsRepliesOnTheirReview() {
        validSeeder().seed();

        final Review review = reviewBy("The Blue Truck", "alice");
        assertNotNull(review.getReply());
        assertEquals("Thanks Alice!", review.getReply().getText());
        assertEquals(LocalDateTime.of(2026, 11, 4, 9, 30), review.getReply().getTimestamp());
        assertNull(reviewBy("Furusato", "bob").getReply());
    }

    @Test
    void replyToUnknownReviewThrows() {
        final DatabaseSeeder seeder = seederFor(withReplies("replies_unknown_review.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("'r9'"));
    }

    @Test
    void secondReplyToTheSameReviewThrows() {
        final DatabaseSeeder seeder = seederFor(withReplies("replies_duplicate.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("line 3"));
    }

    @Test
    void replyBeforeItsReviewThrows() {
        final DatabaseSeeder seeder = seederFor(withReplies("replies_before_review.csv"));

        assertTrue(seedFails(seeder).getMessage().contains("line 2"));
    }

    // ----- clearing -----

    @Test
    void clearFoodTrucksRemovesEveryTruck() {
        final DatabaseSeeder seeder = validSeeder();
        seeder.seed();

        seeder.clearFoodTrucks();

        assertTrue(storage.loadAllTrucks().isEmpty());
        assertNull(storage.loadFoodTruck("The Blue Truck"));
    }

    @Test
    void clearThenSeedRestoresTheCsvData() {
        final DatabaseSeeder seeder = validSeeder();
        seeder.seed();

        seeder.clearFoodTrucks();
        seeder.seed();

        assertEquals(2, storage.loadAllTrucks().size());
        final FoodTruck truck = storage.loadFoodTruck("The Blue Truck");
        assertEquals(List.of("Canadian", "Fast Food"), truck.getCuisineType());
        assertEquals(2, truck.getMenu().size());
        assertEquals(2, truck.getReviews().size());
    }
}
