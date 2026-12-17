package elevator;

import elevator.api.Direction;
import elevator.api.ElevatorDecision;
import elevator.api.IElevatorStrategy;
import elevator.model.Building;
import elevator.model.Elevator;
import elevator.model.Passenger;
import elevator.model.Simulation;
import elevator.model.Statistics;
import elevator.scenario.AbstractScenario;
import elevator.strategy.FIFOStrategy;
import elevator.strategy.NearestCarStrategy;
import elevator.strategy.ScanStrategy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/*
 * All the JUnit tests of the project, grouped in one file
 * (Moodle accepts at most 20 files). Each class below tests one part of the model.
 */

/** Small configurable scenario used by the unit tests. */
class TestScenario extends AbstractScenario {
    TestScenario(int floors, int elevators, int employees, int capacity,
                 int weightCapacity, int secondsPerFloor, long duration) {
        super(floors, elevators, employees, capacity, weightCapacity, secondsPerFloor, duration);
    }
}

class PassengerTest {
    private static final long ARRIVAL = 8 * 3600;
    private static final long LUNCH = 12 * 3600;
    private static final long LUNCH_DURATION = 45 * 60;
    private static final long DEPARTURE = 17 * 3600;

    private Passenger createPassenger() {
        return new Passenger(1, 80, 5, ARRIVAL, LUNCH, LUNCH_DURATION, DEPARTURE);
    }

    @Test
    void notReadyBeforeArrivalTime() {
        Passenger p = createPassenger();
        assertFalse(p.isReadyToTravel(ARRIVAL - 1));
        assertTrue(p.isReadyToTravel(ARRIVAL));
    }

    @Test
    void makesFourTripsInTheRightOrder() {
        Passenger p = createPassenger();
        int[] expectedDestinations = {5, Passenger.LOBBY_FLOOR, 5, Passenger.LOBBY_FLOOR};
        long[] tripTimes = {ARRIVAL, LUNCH, LUNCH + LUNCH_DURATION, DEPARTURE};
        for (int i = 0; i < expectedDestinations.length; i++) {
            assertTrue(p.isReadyToTravel(tripTimes[i]));
            p.startNextTrip(tripTimes[i]);
            assertEquals(expectedDestinations[i], p.getDestinationFloor());
            p.completeTrip();
            assertEquals(expectedDestinations[i], p.getCurrentFloor());
        }
        assertEquals(0, p.getRemainingTripCount());
        assertFalse(p.isReadyToTravel(DEPARTURE + 1));
    }

    @Test
    void cannotStartANewTripWhileTravelling() {
        Passenger p = createPassenger();
        p.startNextTrip(ARRIVAL);
        assertTrue(p.isTravelling());
        assertFalse(p.isReadyToTravel(DEPARTURE)); // still in the first trip
    }

    @Test
    void directionOfTheTrip() {
        Passenger p = createPassenger();
        p.startNextTrip(ARRIVAL);
        assertTrue(p.isGoingUp());   // lobby -> floor 5
        p.completeTrip();
        p.startNextTrip(LUNCH);
        assertFalse(p.isGoingUp());  // floor 5 -> lobby
    }
}

class ElevatorTest {
    private static final int FLOORS = 5;
    private static final int CAPACITY = 2;
    private static final int WEIGHT_CAPACITY = 150;
    private static final int SECONDS_PER_FLOOR = 3;
    private static final long DAY = 24 * 3600;

    private final Statistics statistics = new Statistics();
    private final Building building = new Building(
            new TestScenario(FLOORS, 1, 0, CAPACITY, WEIGHT_CAPACITY, SECONDS_PER_FLOOR, DAY), statistics);
    private final Elevator elevator = building.getElevatorList().get(0);

    /** Creates a passenger waiting at the lobby who wants to go to {@code workFloor}. */
    private Passenger waitingPassenger(int id, int mass, int workFloor) {
        Passenger p = new Passenger(id, mass, workFloor, 0, DAY, 0, DAY);
        p.startNextTrip(0);
        building.addWaitingPassenger(p);
        return p;
    }

    @Test
    void startsIdleAtTheLobby() {
        assertEquals(Passenger.LOBBY_FLOOR, elevator.getCurrentFloor());
        assertEquals(Direction.IDLE, elevator.getDirection());
    }

    @Test
    void respectsPassengerCapacity() {
        waitingPassenger(0, 60, 3);
        waitingPassenger(1, 60, 3);
        waitingPassenger(2, 20, 3);
        elevator.executeDecision(ElevatorDecision.OPEN_DOORS);
        assertEquals(CAPACITY, elevator.getPassengerCount());
        assertEquals(1, building.getWaitingPassengersGoingUp(Passenger.LOBBY_FLOOR));
    }

    @Test
    void respectsWeightCapacity() {
        waitingPassenger(0, 100, 3);
        waitingPassenger(1, 100, 3); // 200 kg > 150 kg: refused
        elevator.executeDecision(ElevatorDecision.OPEN_DOORS);
        assertEquals(1, elevator.getPassengerCount());
        assertTrue(elevator.getCurrentLoad() <= WEIGHT_CAPACITY);
    }

    @Test
    void travellingOneFloorTakesTheConfiguredTime() {
        elevator.executeDecision(ElevatorDecision.MOVE_UP);
        assertEquals(Direction.UP, elevator.getDirection());
        for (int second = 1; second < SECONDS_PER_FLOOR; second++) {
            elevator.update();
            assertEquals(Passenger.LOBBY_FLOOR, elevator.getCurrentFloor());
        }
        elevator.update();
        assertEquals(Passenger.LOBBY_FLOOR + 1, elevator.getCurrentFloor());
        assertEquals(Direction.IDLE, elevator.getDirection());
        assertEquals(1, statistics.getFloorsTravelled());
    }

    @Test
    void cannotGoBelowTheLobby() {
        elevator.executeDecision(ElevatorDecision.MOVE_DOWN);
        assertEquals(Direction.IDLE, elevator.getDirection());
        assertEquals(Passenger.LOBBY_FLOOR, elevator.getCurrentFloor());
    }

    @Test
    void dropsPassengersAtTheirDestination() {
        Passenger p = waitingPassenger(0, 70, 2);
        elevator.executeDecision(ElevatorDecision.OPEN_DOORS);
        assertTrue(elevator.getDestinationFloors().contains(2));
        elevator.executeDecision(ElevatorDecision.MOVE_UP);
        for (int second = 0; second < SECONDS_PER_FLOOR; second++) {
            elevator.update();
        }
        assertFalse(elevator.hasOpenedDoorsAtCurrentFloor());
        elevator.executeDecision(ElevatorDecision.OPEN_DOORS);
        assertTrue(elevator.hasOpenedDoorsAtCurrentFloor());
        assertEquals(0, elevator.getPassengerCount());
        assertEquals(2, p.getCurrentFloor());
        assertEquals(1, statistics.getPassengersTransported());
        assertEquals(2, statistics.getStops());
    }
}

class BuildingTest {
    private static final long DAY = 24 * 3600;

    private final Building building = new Building(
            new TestScenario(10, 4, 0, 8, 600, 2, DAY), new Statistics());

    @Test
    void usesTheScenarioConfiguration() {
        assertEquals(10, building.getNumberOfFloors());
        assertEquals(4, building.getElevators().size());
    }

    @Test
    void countsWaitingPassengersByDirection() {
        Passenger goingUp = new Passenger(0, 70, 6, 100, DAY, 0, DAY);
        goingUp.startNextTrip(100);
        building.addWaitingPassenger(goingUp);

        Passenger goingDown = new Passenger(1, 70, 6, 0, 50, 0, DAY);
        goingDown.startNextTrip(0);
        goingDown.completeTrip();      // now on floor 6
        goingDown.startNextTrip(200);  // lunch: floor 6 -> lobby
        building.addWaitingPassenger(goingDown);

        assertEquals(1, building.getWaitingPassengersGoingUp(Passenger.LOBBY_FLOOR));
        assertEquals(0, building.getWaitingPassengersGoingDown(Passenger.LOBBY_FLOOR));
        assertEquals(1, building.getWaitingPassengersGoingDown(6));
        assertEquals(100, building.getOldestWaitingRequestTime(Passenger.LOBBY_FLOOR));
        assertEquals(200, building.getOldestWaitingRequestTime(6));
        assertEquals(2, building.getTotalWaitingPassengers());
    }

    @Test
    void nobodyWaitingGivesMaxValue() {
        assertEquals(Long.MAX_VALUE, building.getOldestWaitingRequestTime(3));
    }

    @Test
    void invalidFloorIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> building.getWaitingPassengersGoingUp(0));
        assertThrows(IllegalArgumentException.class, () -> building.getWaitingPassengersGoingUp(11));
    }
}

class StatisticsTest {
    private static final double DELTA = 1e-9;

    @Test
    void emptyStatisticsAreZero() {
        Statistics stats = new Statistics();
        assertEquals(0, stats.getAverageWaitTime(), DELTA);
        assertEquals(0, stats.getAverageOccupancy(), DELTA);
        assertEquals(0, stats.getMaxWaitTime());
    }

    @Test
    void computesAverageAndMaximumWaitTime() {
        Statistics stats = new Statistics();
        stats.recordBoarding(10);
        stats.recordBoarding(30);
        stats.recordBoarding(5);
        assertEquals(15, stats.getAverageWaitTime(), DELTA);
        assertEquals(30, stats.getMaxWaitTime());
    }

    @Test
    void computesAverageOccupancy() {
        Statistics stats = new Statistics();
        stats.recordFloorTravelled(2);
        stats.recordFloorTravelled(0);
        stats.recordFloorTravelled(1);
        assertEquals(3, stats.getFloorsTravelled());
        assertEquals(1.0, stats.getAverageOccupancy(), DELTA);
    }
}

class SimulationTest {
    private static final long DAY = 24 * 3600;
    private static final int TRIPS_PER_EMPLOYEE = 4;
    private static final long SEED = 42;

    private final TestScenario scenario = new TestScenario(8, 2, 60, 6, 500, 2, DAY);

    @Test
    void tickAdvancesTimeByOneSecond() {
        Simulation simulation = new Simulation(scenario, new FIFOStrategy(), SEED);
        simulation.tick();
        simulation.tick();
        assertEquals(2, simulation.getCurrentTime());
    }

    @Test
    void everyStrategyTransportsEveryTripOfTheDay() {
        List<IElevatorStrategy> strategies =
                List.of(new FIFOStrategy(), new ScanStrategy(), new NearestCarStrategy());
        for (IElevatorStrategy strategy : strategies) {
            Simulation simulation = new Simulation(scenario, strategy, SEED);
            simulation.run();
            Statistics stats = simulation.getStatistics();
            assertEquals(scenario.getEmployeeCount() * TRIPS_PER_EMPLOYEE,
                    stats.getPassengersTransported(), strategy.getName());
            assertEquals(0, simulation.getBuilding().getTotalWaitingPassengers(), strategy.getName());
            assertTrue(stats.getAverageWaitTime() <= stats.getMaxWaitTime(), strategy.getName());
        }
    }

    @Test
    void sameSeedGivesSameResults() {
        Simulation first = new Simulation(scenario, new ScanStrategy(), SEED);
        Simulation second = new Simulation(scenario, new ScanStrategy(), SEED);
        first.run();
        second.run();
        assertEquals(first.report(), second.report());
    }

    @Test
    void worksWithASingleElevatorAndTwoFloors() {
        TestScenario tiny = new TestScenario(2, 1, 5, 1, 200, 1, DAY);
        Simulation simulation = new Simulation(tiny, new NearestCarStrategy(), SEED);
        simulation.run();
        assertEquals(5 * TRIPS_PER_EMPLOYEE, simulation.getStatistics().getPassengersTransported());
    }
}
