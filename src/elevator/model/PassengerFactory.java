package elevator.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Creates the employees of a building with random but realistic schedules.
 * A seed is used so that the same scenario always produces the same
 * passengers: every strategy is then compared on exactly the same day.
 */
public class PassengerFactory {
    private static final int SECONDS_PER_MINUTE = 60;
    private static final int SECONDS_PER_HOUR = 3600;

    private static final long ARRIVAL_EARLIEST = 7 * SECONDS_PER_HOUR + 30 * SECONDS_PER_MINUTE;
    private static final long ARRIVAL_LATEST = 9 * SECONDS_PER_HOUR;
    private static final long LUNCH_EARLIEST = 11 * SECONDS_PER_HOUR + 30 * SECONDS_PER_MINUTE;
    private static final long LUNCH_LATEST = 13 * SECONDS_PER_HOUR;
    private static final long LUNCH_SHORTEST = 30 * SECONDS_PER_MINUTE;
    private static final long LUNCH_LONGEST = 90 * SECONDS_PER_MINUTE;
    private static final long DEPARTURE_EARLIEST = 16 * SECONDS_PER_HOUR;
    private static final long DEPARTURE_LATEST = 18 * SECONDS_PER_HOUR;
    private static final int MASS_MIN_KG = 50;
    private static final int MASS_MAX_KG = 110;

    /** Lowest floor where someone can work (the lobby has no offices). */
    private static final int FIRST_WORK_FLOOR = Passenger.LOBBY_FLOOR + 1;

    private final Random random;

    /** @param seed seed of the random generator (same seed = same passengers) */
    public PassengerFactory(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Creates {@code count} passengers working on floors 2 to {@code floorCount}.
     *
     * @throws IllegalArgumentException if the building has fewer than 2 floors
     *                                  or if count is negative
     */
    public List<Passenger> createPassengers(int count, int floorCount) {
        if (floorCount < FIRST_WORK_FLOOR) {
            throw new IllegalArgumentException("A building needs at least " + FIRST_WORK_FLOOR + " floors");
        }
        if (count < 0) {
            throw new IllegalArgumentException("Negative number of passengers: " + count);
        }
        List<Passenger> passengers = new ArrayList<>();
        for (int id = 0; id < count; id++) {
            passengers.add(createPassenger(id, floorCount));
        }
        return passengers;
    }

    private Passenger createPassenger(int id, int floorCount) {
        int mass = (int) randomBetween(MASS_MIN_KG, MASS_MAX_KG);
        int workFloor = (int) randomBetween(FIRST_WORK_FLOOR, floorCount);
        long arrival = randomBetween(ARRIVAL_EARLIEST, ARRIVAL_LATEST);
        long lunch = randomBetween(LUNCH_EARLIEST, LUNCH_LATEST);
        long lunchDuration = randomBetween(LUNCH_SHORTEST, LUNCH_LONGEST);
        long departure = randomBetween(DEPARTURE_EARLIEST, DEPARTURE_LATEST);
        return new Passenger(id, mass, workFloor, arrival, lunch, lunchDuration, departure);
    }

    /** Random value between min and max, both included. */
    private long randomBetween(long min, long max) {
        return min + (long) (random.nextDouble() * (max - min + 1));
    }
}
