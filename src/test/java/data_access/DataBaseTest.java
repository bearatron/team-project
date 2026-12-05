    package data_access;

    import java.io.IOException;
    import java.math.BigDecimal;
    import java.nio.file.Files;
    import java.nio.file.Path;
    import java.nio.file.Paths;
    import java.nio.file.StandardCopyOption;
    import java.sql.SQLException;
    import java.time.LocalDateTime;
    import java.time.temporal.ChronoUnit;
    import java.util.List;
    import java.util.Map;
    import java.util.Objects;
    import java.util.Set;

    import entities.*;
    import org.apache.commons.lang3.tuple.Pair;
    import org.junit.jupiter.api.AfterEach;
    import org.junit.jupiter.api.BeforeEach;
    import org.junit.jupiter.api.Test;
    import org.junit.jupiter.api.io.TempDir;

    import static org.junit.jupiter.api.Assertions.*;

    class DataBaseTest {

        private static final Path SCHEMA_PATH = Paths.get("src/test/java/data_access/schema.db");
        private static final Path TEST_PATH = Paths.get("src/test/java/data_access/test.db");

        private DataBase database;
        private User owner;
        private User otherOwner;
        private User reviewer;

        /**
         * Gives every test a fresh copy of the empty schema.
         */
        @BeforeEach
        void setUp() throws IOException, SQLException {
            Files.copy(SCHEMA_PATH, TEST_PATH, StandardCopyOption.REPLACE_EXISTING);
            this.database = new DataBase(TEST_PATH.toString());

            this.owner = new User("owner_account", UserType.OWNER);
            database.storeUser(owner, "owner_password");
            this.otherOwner = new User("other_owner_account", UserType.OWNER);
            database.storeUser(otherOwner, "other_owner_password");

            this.reviewer = new User("reviewer_account", UserType.REVIEWER);
            database.storeUser(reviewer, "reviewer_password");
        }

        /**
         * Removes the copy so no state leaks between tests.
         */
        @AfterEach
        void tearDown() throws IOException {
            Files.deleteIfExists(TEST_PATH);
        }

        @Test
        void testSetUp() throws SQLException {
            assertTrue(Files.exists(TEST_PATH));
            assertNotNull(database.getUser("owner_account"));
            assertNotNull(database.getUser("reviewer_account"));
        }

        @Test
        void getUserThatDoesNotExistReturnsNull() throws SQLException {
            assertNull(database.getUser("nobody"));
        }

        @Test
        void storingDuplicateUsernameFails() throws SQLException {
            boolean inserted1 =  database.storeUser(new User("Alice", UserType.REVIEWER), "password1");
            boolean inserted2 =  database.storeUser(new User("Alice", UserType.REVIEWER), "password1");
            assertTrue(inserted1);
            assertFalse(inserted2);
        }

        @Test
        void dataPersistsAcrossDatabaseInstances() throws SQLException {
            database.storeUser(new User("Alice", UserType.REVIEWER), "password");

            DataBase reopened = new DataBase(TEST_PATH.toString());

            assertNotNull(reopened.getUser("Alice"));
        }

        @Test
        void loadUnknownTruckReturnsNull() {
            assertNull(database.loadFoodTruck("ghost"));
        }

        @Test
        void saveWithNonexistentOwnerReturnsFalseAndStoresNothing() {
            FoodTruck truck = new FoodTruck("Taco Town", new Location(1.0, 2.0), List.of(), List.of());

            assertFalse(database.saveFoodTruck(truck, new User("nobody", UserType.OWNER)));
            assertNull(database.loadFoodTruck("Taco Town"));
        }

        @Test
        void deleteRemovesOnlyTheTargetTruck() throws SQLException {
            FoodTruck truckA = new FoodTruck("Taco Town", new Location(1.0, 2.0), List.of(), List.of());
            FoodTruck truckB = new FoodTruck("Taco City", new Location(1.0, 2.0), List.of(), List.of());
            database.saveFoodTruck(truckA, owner);
            database.saveFoodTruck(truckB, otherOwner);

            database.deleteFoodTruck(truckA);

            assertNull(database.loadFoodTruck("Taco Town"));
            assertEquals(truckB, database.loadFoodTruck("Taco City"));
        }

        @Test
        void deleteUnknownTruckDoesNotThrow() {
            FoodTruck truck = new FoodTruck("Taco Town", new Location(1.0, 2.0), List.of(), List.of());
            assertDoesNotThrow(() -> database.deleteFoodTruck(truck));
        }

        @Test
        void savedTruckAndLoadedShouldBeEqual() {
            FoodTruck truck = new FoodTruck("Taco Town", new Location(1.0, 2.0), List.of("Mexican"), List.of());
            truck.addMenuItem(new MenuItem("Taco", "Traditional Mexican Taco", new BigDecimal("4.50")));

            Map<Category, Integer> inAppRatings = Map.of(Category.OVERALL, 1, Category.SERVICE, 2, Category.VALUE_FOR_MONEY, 3, Category.FOOD_QUALITY, 4);
            Review inAppReview = Review.fromInApp(reviewer, inAppRatings, "Was very good", List.of(), LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
            inAppReview.setReply(new Reply("Thank you! Hopefully you come back.", LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)));
            truck.addReview(inAppReview);

            Map<Category, Integer> outAppRatings = Map.of(Category.OVERALL, 3, Category.SERVICE, 2, Category.VALUE_FOR_MONEY, 4, Category.FOOD_QUALITY, 5);
            truck.addReview(Review.fromGoogleMaps("outside_reviewer", outAppRatings, "Didn't care for it.", List.of(), LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)));

            database.saveFoodTruck(truck, owner);

            FoodTruck loaded = database.loadFoodTruck("Taco Town");
            assertEquals(truck, loaded);
        }

        @Test
        void deleteThenResaveHasNoLeftoverMenuOrReviewsOrCuisines() {
            FoodTruck truck = new FoodTruck("Taco Town", new Location(1.0, 2.0), List.of("Mexican"), List.of());
            truck.addMenuItem(new MenuItem("Taco", "Traditional Mexican Taco", new BigDecimal("4.50")));

            Map<Category, Integer> ratings = Map.of(Category.OVERALL, 1, Category.SERVICE, 2, Category.VALUE_FOR_MONEY, 3, Category.FOOD_QUALITY, 4);
            truck.addReview(Review.fromInApp(reviewer, ratings, "Was very good", List.of(), LocalDateTime.now()));

            database.saveFoodTruck(truck, owner);
            database.deleteFoodTruck(truck);

            truck = new FoodTruck("Taco Town", new Location(2.0, 1.0), List.of(), List.of());
            database.saveFoodTruck(truck, owner);

            assertEquals(truck, database.loadFoodTruck("Taco Town"));
        }

        @Test
        void getTruckByOwnerReturnsTheirTruck() {
            FoodTruck truck = new FoodTruck("Taco Town", new Location(1.0, 2.0), List.of(), List.of());
            database.saveFoodTruck(truck, owner);

            assertEquals(truck, database.getTruckByOwner(owner));
        }

        @Test
        void getTruckByOwnerWithNoTruckReturnsNull() {
            assertNull(database.getTruckByOwner(owner));
        }

        @Test
        void loadAllTrucksOnEmptyDatabaseIsEmpty() {
            assertTrue(database.loadAllTrucks().isEmpty());
        }

        @Test
        void loadAllTrucksPairsEachTruckWithItsOwner() throws SQLException {
            database.storeUser(otherOwner, "password");

            FoodTruck truckA = new FoodTruck("Taco Town", new Location(1.0, 2.0), List.of(), List.of());
            FoodTruck truckB = new FoodTruck("Taco City", new Location(3.0, 4.0), List.of(), List.of());
            database.saveFoodTruck(truckA, owner);
            database.saveFoodTruck(truckB, otherOwner);

            Set<Pair<FoodTruck, User>> expected = Set.of(Pair.of(truckA, owner), Pair.of(truckB, otherOwner));
            assertEquals(expected, database.loadAllTrucks());
        }

        @Test
        void newUserThenLoadUserRoundTrips() {
            User alice = new User("Alice", UserType.REVIEWER);

            assertTrue(database.newUser(alice, "password"));
            assertFalse(database.newUser(alice, "password"));
            assertEquals(alice, database.loadUser("Alice"));
        }

        @Test
        void loadUnknownUserReturnsNull() {
            assertNull(database.loadUser("nobody"));
        }

        @Test
        void initializeCreatesTables(@TempDir Path dir) throws SQLException {
            DataBase db = new DataBase(dir.resolve("init.db").toString());
            db.initialize();
            assertTrue(db.storeUser(new User("alice", UserType.REVIEWER), "pw"));
        }

        @Test
        void checkPasswordAcceptsCorrectPassword() {
            assertTrue(database.checkPassword("owner_account", "owner_password"));
        }

        @Test
        void checkPasswordRejectsWrongPassword() {
            assertFalse(database.checkPassword("owner_account", "wrong_password"));
        }

        @Test
        void checkPasswordRejectsUnknownUser() {
            assertFalse(database.checkPassword("nobody", "owner_password"));
        }

        @Test
        void checkPasswordIgnoresUsernameCase() {
            assertTrue(database.checkPassword("OWNER_Account", "owner_password"));
        }

        @Test
        void loadUserIgnoresCaseAndReturnsStoredUsername() {
            assertEquals(owner, database.loadUser("OWNER_ACCOUNT"));
        }

        @Test
        void newUserRejectsUsernameDifferingOnlyInCase() {
            assertFalse(database.newUser(new User("Owner_Account", UserType.OWNER), "pw"));
        }

        @Test
        void loadFoodTruckIgnoresCase() {
            FoodTruck truck = new FoodTruck("Taco Truck", new Location(43.66, -79.39), List.of(), List.of());
            assertTrue(database.saveFoodTruck(truck, owner));
            assertNotNull(database.loadFoodTruck("taco truck"));
        }
    }