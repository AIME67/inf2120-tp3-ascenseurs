package elevator.scenario;

/** Scenario A: small office building, 3 floors, 1 elevator, 45 employees. */
public class SmallOfficeScenario extends AbstractScenario {
    private static final int FLOORS = 3;
    private static final int ELEVATORS = 1;
    private static final int EMPLOYEES = 45;
    private static final int CAPACITY = 8;
    private static final int WEIGHT_CAPACITY_KG = 630;
    private static final int SECONDS_PER_FLOOR = 3;

    public SmallOfficeScenario() {
        super(FLOORS, ELEVATORS, EMPLOYEES, CAPACITY, WEIGHT_CAPACITY_KG,
                SECONDS_PER_FLOOR, FULL_DAY_IN_SECONDS);
    }
}
