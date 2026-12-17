package elevator.strategy;

import elevator.api.Direction;
import elevator.api.ElevatorContext;
import elevator.api.ElevatorDecision;
import elevator.api.IBuilding;
import elevator.api.IElevator;

import java.util.HashMap;
import java.util.Map;

/**
 * Strategy 2 - SCAN (sweep).
 * The elevator keeps going in its current direction as long as there are
 * requests further that way, stopping at every floor where someone gets off
 * or waits. When nothing is left ahead, it reverses its direction.
 */
public class ScanStrategy extends AbstractStrategy {
    /** Current sweep direction of each elevator, keyed by elevator id. */
    private final Map<Integer, Direction> sweepDirections = new HashMap<>();

    @Override
    public ElevatorDecision chooseNextAction(ElevatorContext context) {
        IBuilding building = context.getBuilding();
        IElevator elevator = context.getElevator();
        int floor = elevator.getCurrentFloor();

        if (shouldOpenDoors(building, elevator)) {
            return ElevatorDecision.OPEN_DOORS;
        }
        Direction sweep = sweepDirections.getOrDefault(elevator.getId(), Direction.UP);
        boolean above = hasRequestAbove(building, elevator, floor);
        boolean below = hasRequestBelow(building, elevator, floor);

        if (sweep == Direction.UP && !above && below) {
            sweep = Direction.DOWN; // nothing left above: reverse
        } else if (sweep == Direction.DOWN && !below && above) {
            sweep = Direction.UP;   // nothing left below: reverse
        }
        sweepDirections.put(elevator.getId(), sweep);

        if (sweep == Direction.UP && above) {
            return ElevatorDecision.MOVE_UP;
        }
        if (sweep == Direction.DOWN && below) {
            return ElevatorDecision.MOVE_DOWN;
        }
        return ElevatorDecision.STAY_IDLE;
    }
}
