package elevator.model;

import elevator.api.Direction;
import elevator.api.ElevatorContext;
import elevator.api.IElevatorStrategy;
import elevator.api.IScenario;

import java.util.List;

/**
 * Simulates one day in a building with a given strategy.
 * Each call to {@link #tick()} advances the simulated time by exactly one second.
 */
public class Simulation {
    private final IScenario scenario;
    private final IElevatorStrategy strategy;
    private final Statistics statistics = new Statistics();
    private final Building building;
    private final List<Passenger> passengers;
    private long currentTime = 0;

    /**
     * @param scenario the building and its day
     * @param strategy the elevator strategy to use (polymorphism: any IElevatorStrategy)
     * @param seed     seed for the random schedules (same seed = same passengers)
     */
    public Simulation(IScenario scenario, IElevatorStrategy strategy, long seed) {
        this(scenario, strategy, new PassengerFactory(seed)
                .createPassengers(scenario.getEmployeeCount(), scenario.getFloorCount()));
    }

    /**
     * Simulation with a hand-made list of passengers (used by the demo and the tests).
     *
     * @param scenario   the building and its day
     * @param strategy   the elevator strategy to use
     * @param passengers the passengers of the day
     */
    public Simulation(IScenario scenario, IElevatorStrategy strategy, List<Passenger> passengers) {
        this.scenario = scenario;
        this.strategy = strategy;
        this.building = new Building(scenario, statistics);
        this.passengers = passengers;
    }

    /** Advances the simulation by one second. */
    public void tick() {
        building.setCurrentTime(currentTime);
        releaseReadyPassengers();
        for (Elevator elevator : building.getElevatorList()) {
            elevator.update();
            if (elevator.getDirection() == Direction.IDLE) {
                ElevatorContext context = new ElevatorContext(building, elevator, currentTime);
                elevator.executeDecision(strategy.chooseNextAction(context));
            }
        }
        currentTime++;
    }

    /** Runs the whole day, until the scenario duration is reached. */
    public void run() {
        while (!isFinished()) {
            tick();
        }
    }

    public boolean isFinished() {
        return currentTime >= scenario.getDurationInSeconds();
    }

    /** Passengers whose next trip time has come start waiting at their floor. */
    private void releaseReadyPassengers() {
        for (Passenger p : passengers) {
            if (p.isReadyToTravel(currentTime)) {
                p.startNextTrip(currentTime);
                building.addWaitingPassenger(p);
            }
        }
    }

    /** Summary printed at the end of the run. */
    public String report() {
        return statistics.report(scenario.getName(), strategy.getName());
    }

    public Statistics getStatistics() {
        return statistics;
    }

    public Building getBuilding() {
        return building;
    }

    public long getCurrentTime() {
        return currentTime;
    }

    public List<Passenger> getPassengers() {
        return passengers;
    }
}
