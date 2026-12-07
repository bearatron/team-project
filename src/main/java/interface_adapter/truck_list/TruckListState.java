package interface_adapter.truck_list;

import java.util.List;

/**
 * The state for the Truck List View Model.
 */
public class TruckListState {
    private List<TruckCardRow> cards = List.of();
    private String errorMessage;

    /**
     * Returns the cards to show, in order.
     *
     * @return the cards; empty if there are no trucks
     */
    public List<TruckCardRow> getCards() {
        return cards;
    }

    /**
     * Sets the cards to show.
     *
     * @param cards the cards, in order
     */
    public void setCards(List<TruckCardRow> cards) {
        this.cards = List.copyOf(cards);
    }

    /**
     * Returns the error message, if the trucks could not be loaded.
     *
     * @return the error message, or null if there is none
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message.
     *
     * @param errorMessage the error message, or null to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
