package elevator;

import elevator.api.IElevatorStrategy;
import elevator.api.IScenario;
import elevator.model.Simulation;
import elevator.scenario.CommercialBuildingScenario;
import elevator.scenario.SkyscraperScenario;
import elevator.scenario.SmallOfficeScenario;
import elevator.strategy.FIFOStrategy;
import elevator.strategy.NearestCarStrategy;
import elevator.strategy.ScanStrategy;

import java.util.List;
import java.util.function.Supplier;

/**
 * Runs every scenario with every strategy and prints the statistics.
 * To add a scenario or a strategy, just add it to one of the two lists.
 */
public class Main {
    /** Same seed for every run: all strategies get exactly the same passengers. */
    private static final long SEED = 2120;

    public static void main(String[] args) {
        List<IScenario> scenarios = List.of(
                new SmallOfficeScenario(),
                new CommercialBuildingScenario(),
                new SkyscraperScenario());

        // A Supplier creates a fresh strategy for each run (strategies remember per-elevator state).
        List<Supplier<IElevatorStrategy>> strategies = List.of(
                FIFOStrategy::new,
                ScanStrategy::new,
                NearestCarStrategy::new);

        for (IScenario scenario : scenarios) {
            for (Supplier<IElevatorStrategy> strategy : strategies) {
                Simulation simulation = new Simulation(scenario, strategy.get(), SEED);
                simulation.run();
                System.out.println(simulation.report());
            }
        }
    }
}
