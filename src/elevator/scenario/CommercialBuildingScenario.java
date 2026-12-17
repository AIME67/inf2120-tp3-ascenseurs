package elevator.scenario;

/** Scenario B: commercial building, 12 floors, 3 elevators, 350 employees. */
public class CommercialBuildingScenario extends AbstractScenario {
    private static final int FLOORS = 12;
    private static final int ELEVATORS = 3;
    private static final int EMPLOYEES = 350;
    private static final int CAPACITY = 12;
    private static final int WEIGHT_CAPACITY_KG = 1000;
    private static final int SECONDS_PER_FLOOR = 2;

    public CommercialBuildingScenario() {
        super(FLOORS, ELEVATORS, EMPLOYEES, CAPACITY, WEIGHT_CAPACITY_KG,
                SECONDS_PER_FLOOR, FULL_DAY_IN_SECONDS);
    }
}
