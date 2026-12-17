package elevator.scenario;

/** Scenario C: skyscraper, 40 floors, 12 elevators, 3000 employees. */
public class SkyscraperScenario extends AbstractScenario {
    private static final int FLOORS = 40;
    private static final int ELEVATORS = 12;
    private static final int EMPLOYEES = 3000;
    private static final int CAPACITY = 20;
    private static final int WEIGHT_CAPACITY_KG = 1600;
    private static final int SECONDS_PER_FLOOR = 1;

    public SkyscraperScenario() {
        super(FLOORS, ELEVATORS, EMPLOYEES, CAPACITY, WEIGHT_CAPACITY_KG,
                SECONDS_PER_FLOOR, FULL_DAY_IN_SECONDS);
    }
}
