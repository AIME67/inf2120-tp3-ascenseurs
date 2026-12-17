# Elevator Simulator — INF2120 TP3

Console elevator simulator written in Java for the course *Programmation II* (INF2120, UQÀM, fall 2026).

The simulation advances one second per `tick()`. Passengers are generated for a building, elevators move
between floors, and a dispatching strategy decides which elevator serves each call. At the end, statistics
are printed (passengers transported, average and maximum waiting time, stops, floors travelled, average occupancy).

## Features

- **3 scenarios**: small office (3 floors, 1 elevator, 45 passengers), commercial building
  (12 floors, 3 elevators, 350 passengers), skyscraper (40 floors, 12 elevators, 3000 passengers).
- **3 strategies**:
  - `FIFOStrategy` — calls are served in order of arrival;
  - `ScanStrategy` — the elevator sweeps up and down, serving calls on its way;
  - `NearestCarStrategy` — nearest available car, express trips, anti-starvation after 60 s, return to the lobby.
- **Statistics** collected for each run.
- **JUnit 5 tests** (21 tests) in `test/elevator/ElevatorSimulatorTests.java`.

## Project structure

```
src/elevator/
  api/        interfaces provided with the assignment (IScenario, IBuilding, IElevator, ...)
  model/      Building, Elevator, Passenger, PassengerFactory, Simulation, Statistics, Trip
  scenario/   AbstractScenario + the 3 scenarios
  strategy/   AbstractStrategy + the 3 strategies
  Main.java   runs every scenario with every strategy
  Demo.java   small second-by-second trace with two passengers
test/elevator/
  ElevatorSimulatorTests.java
```

## Running

With an IDE (IntelliJ IDEA): mark `src` as *Sources Root*, `test` as *Test Sources Root*, add JUnit 5, then run
`elevator.Main` or `elevator.Demo`.

From a terminal (Java 17+):

```bash
javac -d out $(find src -name "*.java")
java -cp out elevator.Main
```

## Note

The interfaces in `src/elevator/api` were provided with the assignment statement; all the other classes are my own work.
