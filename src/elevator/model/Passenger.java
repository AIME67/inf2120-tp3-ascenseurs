package elevator.model;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * An employee of the building. A passenger makes four trips per day:
 * lobby -> work floor (arrival), work floor -> lobby (lunch),
 * lobby -> work floor (back from lunch), work floor -> lobby (departure).
 */
public class Passenger {
    /** Floor 1 is the ground floor / lobby (see IBuilding). */
    public static final int LOBBY_FLOOR = 1;

    private final int id;
    private final int mass;
    private final int workFloor;
    private final long arrivalTime;
    private final long lunchTime;
    private final long lunchDuration;
    private final long departureTime;

    /** Trips not started yet, in chronological order. */
    private final Queue<Trip> plannedTrips = new ArrayDeque<>();

    private int currentFloor = LOBBY_FLOOR;
    private int destinationFloor = LOBBY_FLOOR;
    private long requestTime = 0;
    private boolean travelling = false;

    /**
     * @param id            unique identifier
     * @param mass          mass in kg
     * @param workFloor     floor where the passenger works
     * @param arrivalTime   arrival time (seconds since midnight)
     * @param lunchTime     time the passenger goes down for lunch
     * @param lunchDuration lunch duration in seconds
     * @param departureTime time the passenger leaves the building
     */
    public Passenger(int id, int mass, int workFloor, long arrivalTime,
                     long lunchTime, long lunchDuration, long departureTime) {
        this.id = id;
        this.mass = mass;
        this.workFloor = workFloor;
        this.arrivalTime = arrivalTime;
        this.lunchTime = lunchTime;
        this.lunchDuration = lunchDuration;
        this.departureTime = departureTime;

        plannedTrips.add(new Trip(arrivalTime, workFloor));
        plannedTrips.add(new Trip(lunchTime, LOBBY_FLOOR));
        plannedTrips.add(new Trip(lunchTime + lunchDuration, workFloor));
        plannedTrips.add(new Trip(departureTime, LOBBY_FLOOR));
    }

    /**
     * True if the passenger is not already travelling and the time of
     * their next planned trip has come.
     */
    public boolean isReadyToTravel(long currentTime) {
        return !travelling
                && !plannedTrips.isEmpty()
                && plannedTrips.peek().getStartTime() <= currentTime;
    }

    /** Starts the next planned trip: the passenger now waits for an elevator. */
    public void startNextTrip(long currentTime) {
        Trip trip = plannedTrips.poll();
        destinationFloor = trip.getDestinationFloor();
        requestTime = currentTime;
        travelling = true;
    }

    /** Called when the passenger leaves the elevator at their destination. */
    public void completeTrip() {
        currentFloor = destinationFloor;
        travelling = false;
    }

    /** True if the current trip goes up (destination above the current floor). */
    public boolean isGoingUp() {
        return destinationFloor > currentFloor;
    }

    public int getId() {
        return id;
    }

    public int getMass() {
        return mass;
    }

    public int getWorkFloor() {
        return workFloor;
    }

    public long getArrivalTime() {
        return arrivalTime;
    }

    public long getLunchTime() {
        return lunchTime;
    }

    public long getLunchDuration() {
        return lunchDuration;
    }

    public long getDepartureTime() {
        return departureTime;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public int getDestinationFloor() {
        return destinationFloor;
    }

    public long getRequestTime() {
        return requestTime;
    }

    public boolean isTravelling() {
        return travelling;
    }

    /** Number of trips the passenger still has to make today. */
    public int getRemainingTripCount() {
        return plannedTrips.size();
    }
}
