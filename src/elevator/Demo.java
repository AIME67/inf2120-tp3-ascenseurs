package elevator;

import elevator.api.Direction;
import elevator.model.Elevator;
import elevator.model.Passenger;
import elevator.model.Simulation;
import elevator.scenario.SmallOfficeScenario;
import elevator.strategy.NearestCarStrategy;

import java.util.List;

/**
 * Small demonstration that can be checked by hand: two employees, one
 * elevator, three floors. The state of the elevator is printed second by
 * second, then the statistics, which can be recomputed on paper.
 */
public class Demo {
    private static final int SECONDS_PER_HOUR = 3600;
    private static final int SECONDS_PER_MINUTE = 60;
    private static final long START = 8 * SECONDS_PER_HOUR;          // 8:00:00
    private static final long END_OF_DEMO = START + 20;              // 8:00:20
    private static final long NOT_TODAY = 24 * SECONDS_PER_HOUR;     // trips after the demo
    private static final String[] NAMES = {"Ana", "Ben"};

    public static void main(String[] args) {
        // Ana (70 kg) works on floor 3 and arrives at 8:00:00.
        // Ben (90 kg) works on floor 2 and arrives at 8:00:04.
        Passenger ana = new Passenger(0, 70, 3, START, NOT_TODAY, 0, NOT_TODAY);
        Passenger ben = new Passenger(1, 90, 2, START + 4, NOT_TODAY, 0, NOT_TODAY);
        List<Passenger> passengers = List.of(ana, ben);

        Simulation simulation = new Simulation(new SmallOfficeScenario(), new NearestCarStrategy(), passengers);
        Elevator elevator = simulation.getBuilding().getElevatorList().get(0);

        while (simulation.getCurrentTime() < START) {
            simulation.tick(); // nothing happens before 8:00
        }

        System.out.println("time     | floor | elevator   | on board | event");
        while (simulation.getCurrentTime() <= END_OF_DEMO) {
            long time = simulation.getCurrentTime();
            boolean[] wasTravelling = {ana.isTravelling(), ben.isTravelling()};
            int stopsBefore = simulation.getStatistics().getStops();

            simulation.tick();

            StringBuilder events = new StringBuilder();
            for (Passenger p : passengers) {
                boolean before = wasTravelling[p.getId()];
                if (!before && p.isTravelling()) {
                    events.append(NAMES[p.getId()]).append(" calls the elevator at floor ")
                            .append(p.getCurrentFloor()).append(". ");
                } else if (before && !p.isTravelling()) {
                    events.append(NAMES[p.getId()]).append(" gets off at floor ")
                            .append(p.getCurrentFloor()).append(". ");
                }
            }
            boolean doorsOpened = simulation.getStatistics().getStops() > stopsBefore;
            System.out.printf("%s |   %d   | %-10s | %-8s | %s%n",
                    formatTime(time), elevator.getCurrentFloor(), describe(elevator, doorsOpened),
                    elevator.getDestinationFloors(), events);
        }
        System.out.println();
        System.out.println(simulation.report());
    }

    private static String describe(Elevator elevator, boolean doorsOpened) {
        if (doorsOpened) {
            return "DOORS OPEN";
        }
        if (elevator.getDirection() == Direction.UP) {
            return "going up";
        }
        if (elevator.getDirection() == Direction.DOWN) {
            return "going down";
        }
        return "idle";
    }

    private static String formatTime(long seconds) {
        return String.format("%02d:%02d:%02d", seconds / SECONDS_PER_HOUR,
                (seconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE);
    }
}
