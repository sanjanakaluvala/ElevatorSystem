import java.util.PriorityQueue;
import java.util.Comparator;

// ----- Direction Enum -----
enum Direction {
    UP, DOWN, IDLE
}

// ----- Request Class -----
class Request {
    private final int targetFloor;

    public Request(int targetFloor) {
        if (targetFloor < 0) {
            throw new IllegalArgumentException("Floor number cannot be negative: " + targetFloor);
        }
        this.targetFloor = targetFloor;
    }

    public int getTargetFloor() {
        return targetFloor;
    }

    @Override
    public String toString() {
        return "Request to floor " + targetFloor;
    }
}

// ----- Elevator Operations (Abstraction) -----
interface ElevatorOperations {
    void addRequest(Request request);
    void processRequests();
    int getCurrentFloor();
    Direction getDirection();
}

// ----- Elevator Class -----
class Elevator implements ElevatorOperations {
    private int currentFloor;
    private Direction direction;
    private final PriorityQueue<Request> requests;

    public Elevator() {
        this.currentFloor = 0; // Ground floor
        this.direction = Direction.IDLE;
        // Requests sorted by floor number (closest in current direction gets served first)
        this.requests = new PriorityQueue<>(Comparator.comparingInt(Request::getTargetFloor));
    }

    @Override
    public void addRequest(Request request) {
        requests.offer(request);
        System.out.println("✔ Added " + request);
    }

    @Override
    public void processRequests() {
        while (!requests.isEmpty()) {
            Request request = requests.poll();
            if (request != null) {
                int target = request.getTargetFloor();
                moveToFloor(target);
                stopAtFloor();
            }
        }
        direction = Direction.IDLE;
        System.out.println("✅ Elevator idle at floor " + currentFloor);
    }

    @Override
    public int getCurrentFloor() {
        return currentFloor;
    }

    @Override
    public Direction getDirection() {
        return direction;
    }

    // ----- Internal Behavior -----
    private void moveToFloor(int targetFloor) {
        if (targetFloor == currentFloor) {
            return; // Already at requested floor
        }

        if (targetFloor > currentFloor) {
            direction = Direction.UP;
            while (currentFloor < targetFloor) {
                currentFloor++;
                printStatus();
                sleep(1000);
            }
        } else {
            direction = Direction.DOWN;
            while (currentFloor > targetFloor) {
                currentFloor--;
                printStatus();
                sleep(1000);
            }
        }
    }

    private void stopAtFloor() {
        direction = Direction.IDLE;
        System.out.println("⏸ Elevator stopping at floor " + currentFloor);
        sleep(2000); // Pause for 2 seconds
    }

    private void printStatus() {
        System.out.println("➡ Elevator at floor " + currentFloor + " moving " + direction);
    }

    private void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            // Restore interrupt flag and provide meaningful message
            Thread.currentThread().interrupt();
            System.err.println("⚠ Elevator simulation interrupted: " + e.getMessage());
        }
    }
}

// ----- Elevator Controller -----
class ElevatorController {
    private final Elevator elevator;

    public ElevatorController(Elevator elevator) {
        this.elevator = elevator;
    }

    public void requestElevator(int floor) {
        try {
            elevator.addRequest(new Request(floor));
        } catch (IllegalArgumentException e) {
            System.err.println("⚠ Invalid request ignored: " + e.getMessage());
        }
    }

    public void run() {
        elevator.processRequests();
    }
}

// ----- Main Simulation -----
public class ElevatorSystem {
    public static void main(String[] args) {
        Elevator elevator = new Elevator();
        ElevatorController controller = new ElevatorController(elevator);

        // Add valid requests
        controller.requestElevator(5);
        controller.requestElevator(2);
        controller.requestElevator(8);

        // Invalid request (negative floor) - handled gracefully
        controller.requestElevator(-3);

        // Run simulation
        controller.run();
    }
}
