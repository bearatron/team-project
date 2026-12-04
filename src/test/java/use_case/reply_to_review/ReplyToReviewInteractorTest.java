package use_case.reply_to_review;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import entities.Category;
import entities.FoodTruck;
import entities.Location;
import entities.Reply;
import entities.Review;
import entities.User;
import entities.UserType;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReplyToReviewInteractorTest {
    private static final String OWNER = "owner";
    private static final String OTHER_OWNER = "otherOwner";
    private static final String OWNER_WITHOUT_TRUCK = "newOwner";
    private static final String REVIEWER = "reviewer";
    private static final String TRUCK = "Truck A";
    private static final String OTHER_TRUCK = "Truck B";
    private static final LocalDateTime POSTED = LocalDateTime.of(2026, 1, 1, 12, 0);

    private MockDataAccess data;
    private RecordingPresenter presenter;
    private ReplyToReviewInteractor interactor;
    private Review review;

    @BeforeEach
    void setUp() {
        data = new MockDataAccess();
        presenter = new RecordingPresenter();
        interactor = new ReplyToReviewInteractor(data, presenter);

        data.addUser(new User(OWNER, UserType.OWNER));
        data.addUser(new User(OTHER_OWNER, UserType.OWNER));
        data.addUser(new User(OWNER_WITHOUT_TRUCK, UserType.OWNER));
        data.addUser(new User(REVIEWER, UserType.REVIEWER));

        review = Review.fromInApp(new User(REVIEWER, UserType.REVIEWER), allRated(),
                "Great food", null, POSTED);
        final FoodTruck truck = newTruck(TRUCK);
        truck.addReview(review);
        data.addTruck(OWNER, truck);
        data.addTruck(OTHER_OWNER, newTruck(OTHER_TRUCK));
    }

    private static FoodTruck newTruck(String name) {
        return new FoodTruck(name, new Location(43.66, -79.39), List.of("Korean"), List.of());
    }

    private static Map<Category, Integer> allRated() {
        final Map<Category, Integer> ratings = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            ratings.put(category, 3);
        }
        return ratings;
    }

    private void reply(String username, String truckName, String reviewerName,
                       LocalDateTime timePosted, String text) {
        interactor.execute(new ReplyToReviewInputData(
                username, truckName, reviewerName, timePosted, text));
    }

    private void assertRejected(String message) {
        assertEquals(message, presenter.error);
        assertNull(presenter.output);
        assertNull(review.getReply());
        assertEquals(0, data.saveCount);
    }

    @Test
    void ownerRepliesToReviewOnOwnTruck() {
        reply(OWNER, TRUCK, REVIEWER, POSTED, "Thanks for coming!");

        assertNull(presenter.error);
        assertNotNull(presenter.output);
        assertEquals("Thanks for coming!", review.getReply().getText());
        assertNotNull(review.getReply().getTimestamp());
        assertEquals(REVIEWER, presenter.output.getReviewerName());
        assertEquals("Thanks for coming!", presenter.output.getReplyText());
        assertEquals(1, data.saveCount);
    }

    @Test
    void ownerCanReplyToImportedReview() {
        final Review imported = Review.fromGoogleMaps("Joshua", Map.of(Category.OVERALL, 4),
                "Imported", null, POSTED);
        data.getTruckByName(TRUCK).addReview(imported);

        reply(OWNER, TRUCK, "Joshua", POSTED, "Thanks!");

        assertNull(presenter.error);
        assertEquals("Thanks!", imported.getReply().getText());
    }

    @Test
    void replyTextIsTrimmed() {
        reply(OWNER, TRUCK, REVIEWER, POSTED, "  Thanks!  ");

        assertEquals("Thanks!", review.getReply().getText());
    }

    @Test
    void reviewerCannotReply() {
        reply(REVIEWER, TRUCK, REVIEWER, POSTED, "Thanks!");

        assertRejected("Only owners can reply to reviews.");
    }

    @Test
    void unknownUserCannotReply() {
        reply("nobody", TRUCK, REVIEWER, POSTED, "Thanks!");

        assertRejected("Only owners can reply to reviews.");
    }

    @Test
    void emptyTextIsRejected() {
        reply(OWNER, TRUCK, REVIEWER, POSTED, "");

        assertRejected("The reply cannot be empty.");
    }

    @Test
    void blankTextIsRejected() {
        reply(OWNER, TRUCK, REVIEWER, POSTED, "   ");

        assertRejected("The reply cannot be empty.");
    }

    @Test
    void nullTextIsRejected() {
        reply(OWNER, TRUCK, REVIEWER, POSTED, null);

        assertRejected("The reply cannot be empty.");
    }

    @Test
    void textOfMaximumLengthIsAccepted() {
        reply(OWNER, TRUCK, REVIEWER, POSTED, "a".repeat(Reply.MAX_REPLY_TEXT_LENGTH));

        assertNull(presenter.error);
        assertEquals(Reply.MAX_REPLY_TEXT_LENGTH, review.getReply().getText().length());
    }

    @Test
    void textOverMaximumLengthIsRejected() {
        reply(OWNER, TRUCK, REVIEWER, POSTED, "a".repeat(Reply.MAX_REPLY_TEXT_LENGTH + 1));

        assertRejected("The reply cannot be longer than "
                + Reply.MAX_REPLY_TEXT_LENGTH + " characters.");
    }

    @Test
    void textIsCheckedBeforeTheReviewIsLookedUp() {
        reply(OWNER, TRUCK, "nobody", POSTED, "");

        assertRejected("The reply cannot be empty.");
    }

    @Test
    void unknownReviewerIsRejected() {
        reply(OWNER, TRUCK, "nobody", POSTED, "Thanks!");

        assertRejected("That review does not exist.");
    }

    @Test
    void wrongPostingTimeIsRejected() {
        reply(OWNER, TRUCK, REVIEWER, POSTED.plusMinutes(1), "Thanks!");

        assertRejected("That review does not exist.");
    }

    @Test
    void unknownTruckIsRejected() {
        reply(OWNER, "No Such Truck", REVIEWER, POSTED, "Thanks!");

        assertRejected("That review does not exist.");
    }

    @Test
    void reviewOnAnotherOwnersTruckIsRejected() {
        final Review otherReview = Review.fromGoogleMaps("Sam", Map.of(Category.OVERALL, 5),
                "Nice", null, POSTED);
        data.getTruckByName(OTHER_TRUCK).addReview(otherReview);

        reply(OWNER, OTHER_TRUCK, "Sam", POSTED, "Thanks!");

        assertEquals("You can only reply to reviews on your own truck.", presenter.error);
        assertNull(presenter.output);
        assertNull(otherReview.getReply());
        assertEquals(0, data.saveCount);
    }

    @Test
    void ownerWithoutATruckIsRejected() {
        reply(OWNER_WITHOUT_TRUCK, TRUCK, REVIEWER, POSTED, "Thanks!");

        assertRejected("You can only reply to reviews on your own truck.");
    }

    @Test
    void reviewThatAlreadyHasAReplyIsRejected() {
        reply(OWNER, TRUCK, REVIEWER, POSTED, "First reply");
        presenter.error = null;

        reply(OWNER, TRUCK, REVIEWER, POSTED, "Second reply");

        assertEquals("This review already has a reply.", presenter.error);
        assertEquals("First reply", review.getReply().getText());
        assertEquals(1, data.saveCount);
    }

    // ---------- stubs ----------

    private static class MockDataAccess implements ReplyToReviewDataAccessInterface {
        private final Map<String, User> users = new HashMap<>();
        private final Map<String, FoodTruck> trucksByOwner = new HashMap<>();
        private int saveCount;

        void addUser(User user) {
            users.put(user.getUserName(), user);
        }

        void addTruck(String ownerUsername, FoodTruck truck) {
            trucksByOwner.put(ownerUsername, truck);
        }

        @Override
        public User getUser(String username) {
            return users.get(username);
        }

        @Override
        public FoodTruck getTruckByName(String truckName) {
            for (FoodTruck truck : trucksByOwner.values()) {
                if (truck.getName().equals(truckName)) {
                    return truck;
                }
            }
            return null;
        }

        @Override
        public FoodTruck getTruckByOwner(String username) {
            return trucksByOwner.get(username);
        }

        @Override
        public void save(FoodTruck truck) {
            saveCount++;
        }
    }

    private static class RecordingPresenter implements ReplyToReviewViewOutputBoundary {
        private ReplyToReviewOutputData output;
        private String error;

        @Override
        public void prepareSuccessView(ReplyToReviewOutputData output) {
            this.output = output;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }
}