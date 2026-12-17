package elevator.model;

import elevator.api.IBuilding;
import elevator.api.IElevator;
import elevator.api.IScenario;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The building: its floors, the passengers waiting at each floor, and its
 * elevators. Strategies only see it through the read-only IBuilding view.
 */
public final class Building implements IBuilding {
    private final int floorCount;
    private final List<Elevator> elevators = new ArrayList<>();
    /** waitingQueues.get(floor - 1) = passengers waiting at that floor, oldest first. */
    private final List<List<Passenger>> waitingQueues = new ArrayList<>();
    private long currentTime = 0;

    /** Builds the floors and elevators described by the scenario. */
    public Building(IScenario scenario, Statistics statistics) {
        this.floorCount = scenario.getFloorCount();
        for (int floor = Passenger.LOBBY_FLOOR; floor <= floorCount; floor++) {
            waitingQueues.add(new ArrayList<>());
        }
        for (int id = 0; id < scenario.getElevatorCount(); id++) {
            elevators.add(new Elevator(id, this, statistics,
                    scenario.getElevatorCapacity(),
                    scenario.getElevatorWeightCapacity(),
                    scenario.getFloorTravelTimeInSeconds()));
        }
    }

    /** A passenger starts waiting at their current floor. */
    public void addWaitingPassenger(Passenger p) {
        getWaitingQueue(p.getCurrentFloor()).add(p);
    }

    /** Passengers waiting at {@code floor}, oldest first (used by elevators to board). */
    List<Passenger> getWaitingQueue(int floor) {
        checkFloor(floor);
        return waitingQueues.get(floor - Passenger.LOBBY_FLOOR);
    }

    /** Total number of passengers waiting anywhere in the building. */
    public int getTotalWaitingPassengers() {
        int total = 0;
        for (List<Passenger> queue : waitingQueues) {
            total += queue.size();
        }
        return total;
    }

    /** The concrete elevators (the simulation needs to update them). */
    public List<Elevator> getElevatorList() {
        return Collections.unmodifiableList(elevators);
    }

    public long getCurrentTime() {
        return currentTime;
    }

    /** Called by the simulation at every tick. */
    public void setCurrentTime(long currentTime) {
        this.currentTime = currentTime;
    }

    @Override
    public int getNumberOfFloors() {
        return floorCount;
    }

    @Override
    public int getWaitingPassengersGoingUp(int floor) {
        int count = 0;
        for (Passenger p : getWaitingQueue(floor)) {
            if (p.isGoingUp()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public int getWaitingPassengersGoingDown(int floor) {
        return getWaitingQueue(floor).size() - getWaitingPassengersGoingUp(floor);
    }

    @Override
    public long getOldestWaitingRequestTime(int floor) {
        long oldest = Long.MAX_VALUE;
        for (Passenger p : getWaitingQueue(floor)) {
            oldest = Math.min(oldest, p.getRequestTime());
        }
        return oldest;
    }

    @Override
    public List<IElevator> getElevators() {
        return Collections.unmodifiableList(elevators);
    }

    private void checkFloor(int floor) {
        if (floor < Passenger.LOBBY_FLOOR || floor > floorCount) {
            throw new IllegalArgumentException("No such floor: " + floor);
        }
    }
}
