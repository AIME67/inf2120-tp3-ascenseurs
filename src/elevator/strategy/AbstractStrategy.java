package elevator.strategy;

import elevator.api.ElevatorDecision;
import elevator.api.IBuilding;
import elevator.api.IElevator;
import elevator.api.IElevatorStrategy;

/**
 * Helper methods shared by all the strategies. Each concrete strategy only
 * implements chooseNextAction (polymorphism); the name shown in the
 * statistics is the name of the class.
 */
public abstract class AbstractStrategy implements IElevatorStrategy {
    /** Floor 1 is the ground floor / lobby (see IBuilding). */
    protected static final int LOBBY_FLOOR = 1;

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }

    /** True if at least one passenger is waiting at {@code floor}. */
    protected boolean hasWaitingPassengers(IBuilding building, int floor) {
        return building.getWaitingPassengersGoingUp(floor)
                + building.getWaitingPassengersGoingDown(floor) > 0;
    }

    /**
     * True if opening the doors here is useful: someone on board gets off here,
     * or someone waits here and the doors were not opened yet (or the elevator
     * is empty, so it surely has room for them).
     */
    protected boolean shouldOpenDoors(IBuilding building, IElevator elevator) {
        int floor = elevator.getCurrentFloor();
        if (elevator.getDestinationFloors().contains(floor)) {
            return true;
        }
        return hasWaitingPassengers(building, floor)
                && (!elevator.hasOpenedDoorsAtCurrentFloor() || elevator.getDestinationFloors().isEmpty());
    }

    /** Decision that brings the elevator one floor closer to {@code target}. */
    protected ElevatorDecision moveToward(IElevator elevator, int target) {
        int floor = elevator.getCurrentFloor();
        if (target > floor) {
            return ElevatorDecision.MOVE_UP;
        }
        if (target < floor) {
            return ElevatorDecision.MOVE_DOWN;
        }
        return ElevatorDecision.STAY_IDLE;
    }

    /** True if a passenger on board or waiting needs this elevator above {@code floor}. */
    protected boolean hasRequestAbove(IBuilding building, IElevator elevator, int floor) {
        for (int dest : elevator.getDestinationFloors()) {
            if (dest > floor) {
                return true;
            }
        }
        for (int f = floor + 1; f <= building.getNumberOfFloors(); f++) {
            if (hasWaitingPassengers(building, f)) {
                return true;
            }
        }
        return false;
    }

    /** True if a passenger on board or waiting needs this elevator below {@code floor}. */
    protected boolean hasRequestBelow(IBuilding building, IElevator elevator, int floor) {
        for (int dest : elevator.getDestinationFloors()) {
            if (dest < floor) {
                return true;
            }
        }
        for (int f = floor - 1; f >= LOBBY_FLOOR; f--) {
            if (hasWaitingPassengers(building, f)) {
                return true;
            }
        }
        return false;
    }
}
