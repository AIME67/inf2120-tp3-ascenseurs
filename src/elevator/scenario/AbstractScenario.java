package elevator.scenario;

import elevator.api.IScenario;

/**
 * Common base of every scenario: it stores the configuration values and
 * implements the IScenario getters. A new scenario only needs a new subclass
 * that calls this constructor with its own values.
 */
public abstract class AbstractScenario implements IScenario {
    /** By default, the simulated day lasts 24 hours (seconds since midnight). */
    protected static final long FULL_DAY_IN_SECONDS = 24 * 3600;

    private final int floorCount;
    private final int elevatorCount;
    private final int employeeCount;
    private final int elevatorCapacity;
    private final int elevatorWeightCapacity;
    private final int floorTravelTimeInSeconds;
    private final long durationInSeconds;

    protected AbstractScenario(int floorCount, int elevatorCount, int employeeCount,
                               int elevatorCapacity, int elevatorWeightCapacity,
                               int floorTravelTimeInSeconds, long durationInSeconds) {
        this.floorCount = floorCount;
        this.elevatorCount = elevatorCount;
        this.employeeCount = employeeCount;
        this.elevatorCapacity = elevatorCapacity;
        this.elevatorWeightCapacity = elevatorWeightCapacity;
        this.floorTravelTimeInSeconds = floorTravelTimeInSeconds;
        this.durationInSeconds = durationInSeconds;
    }

    /** The name of a scenario is the name of its class (e.g. SmallOfficeScenario). */
    @Override
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override
    public int getFloorCount() {
        return floorCount;
    }

    @Override
    public int getElevatorCount() {
        return elevatorCount;
    }

    @Override
    public int getEmployeeCount() {
        return employeeCount;
    }

    @Override
    public int getElevatorCapacity() {
        return elevatorCapacity;
    }

    @Override
    public int getElevatorWeightCapacity() {
        return elevatorWeightCapacity;
    }

    @Override
    public int getFloorTravelTimeInSeconds() {
        return floorTravelTimeInSeconds;
    }

    @Override
    public long getDurationInSeconds() {
        return durationInSeconds;
    }
}
