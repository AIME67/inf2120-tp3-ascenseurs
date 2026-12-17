package elevator.model;

import elevator.api.Direction;
import elevator.api.ElevatorDecision;
import elevator.api.IElevator;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * One elevator car. It moves one floor at a time (taking a configurable
 * number of seconds per floor), and loads or unloads passengers when a
 * strategy asks it to open its doors. It never exceeds its capacity,
 * neither in number of passengers nor in kg.
 */
public class Elevator implements IElevator {
    private final int id;
    private final Building building;
    private final Statistics statistics;
    private final int passengerCapacity;
    private final int weightCapacity;
    private final int floorTravelTime;

    private final List<Passenger> passengers = new ArrayList<>();
    private int currentFloor = Passenger.LOBBY_FLOOR;
    private Direction direction = Direction.IDLE;
    private int remainingTravelTime = 0;
    private boolean doorsOpenedAtCurrentFloor = false;

    /**
     * @param id                0-based identifier, unique in the building
     * @param building          building served by this elevator
     * @param statistics        where events are reported
     * @param passengerCapacity maximum number of passengers on board
     * @param weightCapacity    maximum total mass on board, in kg
     * @param floorTravelTime   seconds needed to travel one floor (at least 1)
     */
    public Elevator(int id, Building building, Statistics statistics,
                    int passengerCapacity, int weightCapacity, int floorTravelTime) {
        if (floorTravelTime < 1) {
            throw new IllegalArgumentException("Travel time per floor must be at least 1 second");
        }
        this.id = id;
        this.building = building;
        this.statistics = statistics;
        this.passengerCapacity = passengerCapacity;
        this.weightCapacity = weightCapacity;
        this.floorTravelTime = floorTravelTime;
    }

    /**
     * Advances the elevator by one second. If it is moving, it gets closer
     * to the next floor; once there, it becomes IDLE again.
     */
    public void update() {
        if (direction == Direction.IDLE) {
            return;
        }
        remainingTravelTime--;
        if (remainingTravelTime == 0) {
            currentFloor += (direction == Direction.UP) ? 1 : -1;
            statistics.recordFloorTravelled(passengers.size());
            doorsOpenedAtCurrentFloor = false;
            direction = Direction.IDLE;
        }
    }

    @Override
    public void executeDecision(ElevatorDecision decision) {
        if (direction != Direction.IDLE) {
            return; // already committed to reaching the next floor
        }
        switch (decision) {
            case MOVE_UP:
                startMoving(Direction.UP, currentFloor < building.getNumberOfFloors());
                break;
            case MOVE_DOWN:
                startMoving(Direction.DOWN, currentFloor > Passenger.LOBBY_FLOOR);
                break;
            case OPEN_DOORS:
                openDoors();
                break;
            case STAY_IDLE:
            default:
                break;
        }
    }

    private void startMoving(Direction newDirection, boolean possible) {
        if (possible) {
            direction = newDirection;
            remainingTravelTime = floorTravelTime;
        }
    }

    /** Unloads the passengers who arrived, then boards as many waiting passengers as possible. */
    private void openDoors() {
        statistics.recordStop();
        doorsOpenedAtCurrentFloor = true;
        unloadPassengers();
        boardPassengers();
    }

    private void unloadPassengers() {
        Iterator<Passenger> it = passengers.iterator();
        while (it.hasNext()) {
            Passenger p = it.next();
            if (p.getDestinationFloor() == currentFloor) {
                it.remove();
                p.completeTrip();
                statistics.recordArrival();
            }
        }
    }

    private void boardPassengers() {
        Iterator<Passenger> it = building.getWaitingQueue(currentFloor).iterator();
        while (it.hasNext()) {
            Passenger p = it.next();
            if (canBoard(p)) {
                it.remove();
                passengers.add(p);
                statistics.recordBoarding(building.getCurrentTime() - p.getRequestTime());
            }
        }
    }

    /** True if the passenger fits, both in number of places and in kg. */
    public boolean canBoard(Passenger p) {
        return passengers.size() < passengerCapacity
                && getCurrentLoad() + p.getMass() <= weightCapacity;
    }

    /** Total mass currently on board, in kg. */
    public int getCurrentLoad() {
        int load = 0;
        for (Passenger p : passengers) {
            load += p.getMass();
        }
        return load;
    }

    public boolean isFull() {
        return passengers.size() >= passengerCapacity;
    }

    public int getPassengerCount() {
        return passengers.size();
    }

    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    public int getWeightCapacity() {
        return weightCapacity;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public int getCurrentFloor() {
        return currentFloor;
    }

    @Override
    public Direction getDirection() {
        return direction;
    }

    @Override
    public List<Integer> getDestinationFloors() {
        List<Integer> floors = new ArrayList<>();
        for (Passenger p : passengers) {
            floors.add(p.getDestinationFloor());
        }
        return floors;
    }

    @Override
    public boolean hasOpenedDoorsAtCurrentFloor() {
        return doorsOpenedAtCurrentFloor;
    }
}
