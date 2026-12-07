package use_case;

/**
 * What the owner use cases tell the user when their changes can't be saved,
 * for example because the database can't be reached.
 */
public final class SaveFailure {

    /** The message shown when saving fails. */
    public static final String MESSAGE = "Your changes couldn't be saved. Please try again.";

    private SaveFailure() {
        // Constants only: not meant to be instantiated.
    }
}
