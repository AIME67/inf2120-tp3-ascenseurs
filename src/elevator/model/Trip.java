package elevator.model;

/**
 * One planned trip of a passenger: at (or after) a given time of day,
 * the passenger wants to reach a given floor.
 */
public class Trip {
    private final long startTime;
    private final int destinationFloor;

    /**
     * @param startTime        earliest time (seconds since midnight) the trip can begin
     * @param destinationFloor floor the passenger wants to reach
     */
    public Trip(long startTime, int destinationFloor) {
        this.startTime = startTime;
        this.destinationFloor = destinationFloor;
    }

    public long getStartTime() {
        return startTime;
    }

    public int getDestinationFloor() {
        return destinationFloor;
    }
}
