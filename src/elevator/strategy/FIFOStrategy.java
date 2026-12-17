package elevator.strategy;

import elevator.api.ElevatorContext;
import elevator.api.ElevatorDecision;
import elevator.api.IBuilding;
import elevator.api.IElevator;

import java.util.HashMap;
import java.util.Map;

/**
 * Strategy 1 - First In, First Out.
 * Passengers on board are dropped off in the order they boarded.
 * An empty elevator goes to the floor with the oldest waiting request
 * that no other elevator is already going to.
 */
public class FIFOStrategy extends AbstractStrategy {
    private static final int NO_TARGET = -1;

    /** Pickup floor each elevator is going to, keyed by elevator id. */
    private final Map<Integer, Integer> pickupTargets = new HashMap<>();

    @Override
    public ElevatorDecision chooseNextAction(ElevatorContext context) {
        IBuilding building = context.getBuilding();
        IElevator elevator = context.getElevator();
        int floor = elevator.getCurrentFloor();

        if (pickupTargets.getOrDefault(elevator.getId(), NO_TARGET) == floor) {
            pickupTargets.remove(elevator.getId()); // pickup floor reached
        }
        // An empty elevator on its way to the oldest request does not stop elsewhere.
        int current = pickupTargets.getOrDefault(elevator.getId(), NO_TARGET);
        if (current != NO_TARGET && elevator.getDestinationFloors().isEmpty()
                && hasWaitingPassengers(building, current)) {
            return moveToward(elevator, current);
        }
        if (shouldOpenHere(building, elevator)) {
            return ElevatorDecision.OPEN_DOORS;
        }
        // Passengers on board: serve the first one who boarded.
        if (!elevator.getDestinationFloors().isEmpty()) {
            return moveToward(elevator, elevator.getDestinationFloors().get(0));
        }
        // Empty elevator: go to the oldest request.
        int target = pickupTargets.getOrDefault(elevator.getId(), NO_TARGET);
        if (target == NO_TARGET || !hasWaitingPassengers(building, target)) {
            target = findOldestUnassignedRequest(building, elevator.getId());
        }
        if (target == NO_TARGET) {
            pickupTargets.remove(elevator.getId());
            return ElevatorDecision.STAY_IDLE;
        }
        pickupTargets.put(elevator.getId(), target);
        return moveToward(elevator, target);
    }

    /** FIFO only stops for a passenger on board, or to pick people up when empty. */
    private boolean shouldOpenHere(IBuilding building, IElevator elevator) {
        int floor = elevator.getCurrentFloor();
        if (elevator.getDestinationFloors().contains(floor)) {
            return true;
        }
        return elevator.getDestinationFloors().isEmpty() && hasWaitingPassengers(building, floor);
    }

    /** Floor whose oldest waiting passenger has waited the longest, ignoring floors taken by other elevators. */
    private int findOldestUnassignedRequest(IBuilding building, int elevatorId) {
        int best = NO_TARGET;
        long bestTime = Long.MAX_VALUE;
        for (int f = LOBBY_FLOOR; f <= building.getNumberOfFloors(); f++) {
            long time = building.getOldestWaitingRequestTime(f);
            if (time < bestTime && !isTargetOfAnotherElevator(f, elevatorId)) {
                bestTime = time;
                best = f;
            }
        }
        return best;
    }

    private boolean isTargetOfAnotherElevator(int floor, int elevatorId) {
        for (Map.Entry<Integer, Integer> entry : pickupTargets.entrySet()) {
            if (entry.getKey() != elevatorId && entry.getValue() == floor) {
                return true;
            }
        }
        return false;
    }
}
