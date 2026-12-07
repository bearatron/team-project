package interface_adapter.top_bar;

/** The owner action shown in the top bar. */
public enum OwnerTruckAction {
    NONE(""),
    CREATE("Create my truck"),
    EDIT("Edit my truck"),
    CHECK("Check my truck");

    private final String label;

    OwnerTruckAction(String label) {
        this.label = label;
    }

    /**
     * Returns the label displayed on the action button.
     *
     * @return the button label
     */
    public String getLabel() {
        return label;
    }
}
