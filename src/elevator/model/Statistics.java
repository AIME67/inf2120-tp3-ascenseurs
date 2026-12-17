package elevator.model;

import java.util.Locale;

/**
 * Collects the statistics of one simulation run. The elevators report
 * every event (boarding, arrival, stop, floor travelled) to this object.
 * New statistics can be added here without touching the other classes.
 */
public class Statistics {
    private static final String SEPARATOR = "================================";
    private static final Locale DISPLAY_LOCALE = Locale.CANADA_FRENCH;

    private int passengersTransported = 0;
    private int boardings = 0;
    private long totalWaitTime = 0;
    private long maxWaitTime = 0;
    private int stops = 0;
    private int floorsTravelled = 0;
    /** Sum, over every floor travelled, of the number of passengers on board. */
    private long passengersOnBoardPerFloor = 0;

    /** A passenger entered an elevator after waiting {@code waitTime} seconds. */
    public void recordBoarding(long waitTime) {
        boardings++;
        totalWaitTime += waitTime;
        maxWaitTime = Math.max(maxWaitTime, waitTime);
    }

    /** A passenger left an elevator at their destination. */
    public void recordArrival() {
        passengersTransported++;
    }

    /** An elevator opened its doors. */
    public void recordStop() {
        stops++;
    }

    /** An elevator travelled one floor carrying {@code passengersOnBoard} people. */
    public void recordFloorTravelled(int passengersOnBoard) {
        floorsTravelled++;
        passengersOnBoardPerFloor += passengersOnBoard;
    }

    public int getPassengersTransported() {
        return passengersTransported;
    }

    /** Average wait time in seconds, or 0 if nobody boarded. */
    public double getAverageWaitTime() {
        return boardings == 0 ? 0 : (double) totalWaitTime / boardings;
    }

    public long getMaxWaitTime() {
        return maxWaitTime;
    }

    public int getStops() {
        return stops;
    }

    public int getFloorsTravelled() {
        return floorsTravelled;
    }

    /** Average number of passengers on board per floor travelled, or 0 if no travel. */
    public double getAverageOccupancy() {
        return floorsTravelled == 0 ? 0 : (double) passengersOnBoardPerFloor / floorsTravelled;
    }

    /** Builds the summary printed at the end of a run. */
    public String report(String scenarioName, String strategyName) {
        return SEPARATOR + "\n"
                + scenarioName + "\n"
                + strategyName + "\n"
                + SEPARATOR + "\n"
                + "Passengers transported: " + passengersTransported + "\n"
                + String.format(DISPLAY_LOCALE, "Average wait time: %.2f s%n", getAverageWaitTime())
                + "Maximum wait time: " + maxWaitTime + " s\n"
                + "Stops: " + stops + "\n"
                + "Floors travelled: " + floorsTravelled + "\n"
                + String.format(DISPLAY_LOCALE, "Average occupancy: %.2f%n", getAverageOccupancy());
    }
}
