package interface_adapter.create_truck;

import use_case.create_truck.CreateTruckOutputBoundary;
import use_case.create_truck.CreateTruckOutputData;
import use_case.create_truck.CreateTruckResult;

import java.util.function.Consumer;

/** Translates truck assignment results into dialog updates. */
public class CreateTruckPresenter implements CreateTruckOutputBoundary {
    private final Consumer<String> onCreated;
    private final Consumer<String> onError;

    /**
     * Creates the presenter.
     *
     * @param onCreated receives the saved truck name
     * @param onError receives the message to display if creation fails
     */
    public CreateTruckPresenter(Consumer<String> onCreated, Consumer<String> onError) {
        this.onCreated = onCreated;
        this.onError = onError;
    }

    @Override
    public void present(CreateTruckOutputData outputData) {
        if (outputData.result() == CreateTruckResult.CREATED) {
            onCreated.accept(outputData.truckName());
            return;
        }
        final String message = switch (outputData.result()) {
            case NAME_REQUIRED -> "Truck name cannot be empty.";
            case NAME_TAKEN -> "That truck name is already taken. Choose another name.";
            case ALREADY_ASSIGNED -> "Your account already has a truck.";
            case OWNER_REQUIRED -> "Log in as an owner to create a truck.";
            default -> "Could not save your truck. Please try again.";
        };
        onError.accept(message);
    }
}
