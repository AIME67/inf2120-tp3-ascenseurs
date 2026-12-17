package elevator.strategy;

import elevator.api.ElevatorContext;
import elevator.api.ElevatorDecision;
import elevator.api.IBuilding;
import elevator.api.IElevator;

import java.util.HashMap;
import java.util.Map;

/**
 * Strategy 3 - personal strategy: "nearest car + lobby parking".
 * <ul>
 *   <li>With passengers on board, the elevator goes to the closest destination
 *       and stops on the way at every floor where someone waits.</li>
 *   <li>An empty elevator goes to the closest floor where someone waits,
 *       unless another elevator is already going there (no two elevators
 *       chase the same call). It runs express to that floor without stopping
 *       on the way. A call that has waited too long gets priority, so nobody
 *       waits forever on a far floor.</li>
 *   <li>With nothing to do, the elevator goes back to the lobby, where most
 *       trips start (morning arrivals, return from lunch).</li>
 * </ul>
 */
public class NearestCarStrategy extends AbstractStrategy {
    private static final int NO_TARGET = -1;
    /** After this wait, a call gets priority over closer calls (prevents starvation). */
    private static final long STARVATION_LIMIT_SECONDS = 60;

    /** Pickup floor each empty elevator is going to, keyed by elevator id. */
    private final Map<Integer, Integer> pickupTargets = new HashMap<>();

    @Override
    public ElevatorDecision chooseNextAction(ElevatorContext context) {
        IBuilding building = context.getBuilding();
        IElevator elevator = context.getElevator();
        int floor = elevator.getCurrentFloor();

        // An empty elevator going to pick someone up runs express: it does not
        // stop on the way, otherwise it would fill up and never reach that floor.
        Integer target = pickupTargets.get(elevator.getId());
        if (target != null && target != floor && elevator.getDestinationFloors().isEmpty()
                && hasWaitingPassengers(building, target)) {
            return moveToward(elevator, target);
        }
        if (shouldOpenDoors(building, elevator)) {
            pickupTargets.remove(elevator.getId());
            return ElevatorDecision.OPEN_DOORS;
        }
        if (!elevator.getDestinationFloors().isEmpty()) {
            pickupTargets.remove(elevator.getId());
            return moveToward(elevator, closestDestination(elevator));
        }
        int call = findClosestFreeCall(building, elevator, context.getCurrentTime());
        if (call != NO_TARGET) {
            pickupTargets.put(elevator.getId(), call);
            return moveToward(elevator, call);
        }
        pickupTargets.remove(elevator.getId());
        if (floor != LOBBY_FLOOR) {
            return moveToward(elevator, LOBBY_FLOOR); // park at the lobby
        }
        return ElevatorDecision.STAY_IDLE;
    }

    private int closestDestination(IElevator elevator) {
        int floor = elevator.getCurrentFloor();
        int best = elevator.getDestinationFloors().get(0);
        for (int dest : elevator.getDestinationFloors()) {
            if (Math.abs(dest - floor) < Math.abs(best - floor)) {
                best = dest;
            }
        }
        return best;
    }

    /**
     * Floor an empty elevator should go to. Normally the closest free call;
     * but if someone has waited longer than STARVATION_LIMIT_SECONDS, the
     * oldest call comes first, so that far floors are never forgotten.
     */
    private int findClosestFreeCall(IBuilding building, IElevator elevator, long now) {
        int floor = elevator.getCurrentFloor();
        int closest = NO_TARGET;
        int oldest = NO_TARGET;
        long oldestTime = Long.MAX_VALUE;
        for (int f = LOBBY_FLOOR; f <= building.getNumberOfFloors(); f++) {
            if (!hasWaitingPassengers(building, f) || isTargetOfAnotherElevator(f, elevator.getId())) {
                continue;
            }
            if (closest == NO_TARGET || Math.abs(f - floor) < Math.abs(closest - floor)) {
                closest = f;
            }
            long requestTime = building.getOldestWaitingRequestTime(f);
            if (requestTime < oldestTime) {
                oldestTime = requestTime;
                oldest = f;
            }
        }
        if (oldest != NO_TARGET && now - oldestTime > STARVATION_LIMIT_SECONDS) {
            return oldest;
        }
        return closest;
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
