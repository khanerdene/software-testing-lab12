package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplorerTest {

    private enum Event {
        INSERT_COIN,
        EJECT_COIN,
        TURN_CRANK,
        REFILL_TWO
    }

    private final Event[] events = Event.values();
    private final int[] initialGumballs = {0, 1, 3};

    @Test
    void exploresStateSpaceAndPreservesInvariants() {
        int visited = 0;
        int violationCount = 0;
        String shortestViolation = null;

        for (int depth = 0; depth <= 5; depth++) {
            for (int initial : initialGumballs) {
                for (List<Event> sequence : sequences(events, depth)) {
                    GumballMachine machine = new GumballMachine(initial);

                    for (Event event : sequence) {
                        apply(machine, event);
                    }

                    visited++;
                    String violation = findInvariantViolation(machine);
                    if (violation != null) {
                        violationCount++;
                        if (shortestViolation == null) {
                            shortestViolation = formatViolation(initial, sequence, machine, violation);
                        }
                    }
                }
            }
        }

        System.out.printf("Explorer: visited=%d, violations=%d%n", visited, violationCount);
        if (shortestViolation != null) {
            System.out.println("Shortest negative example: " + shortestViolation);
        }

        assertTrue(violationCount == 0,
                "Инвариант зөрчсөн: " + violationCount + ". "
                        + (shortestViolation == null ? "" : shortestViolation));
    }

    private List<List<Event>> sequences(Event[] availableEvents, int depth) {
        List<List<Event>> sequences = new ArrayList<>();
        generateSequences(availableEvents, depth, new ArrayList<>(), sequences);
        return sequences;
    }

    private void generateSequences(Event[] availableEvents, int depth,
                                   List<Event> prefix,
                                   List<List<Event>> sequences) {
        if (prefix.size() == depth) {
            sequences.add(new ArrayList<>(prefix));
            return;
        }

        for (Event event : availableEvents) {
            prefix.add(event);
            generateSequences(availableEvents, depth, prefix, sequences);
            prefix.remove(prefix.size() - 1);
        }
    }

    private void apply(GumballMachine machine, Event event) {
        switch (event) {
            case INSERT_COIN -> machine.insertCoin();
            case EJECT_COIN -> machine.ejectCoin();
            case TURN_CRANK -> machine.turnCrank();
            case REFILL_TWO -> machine.refill(2);
        }
    }

    private String findInvariantViolation(GumballMachine machine) {
        if (machine.getGumballs() < 0) {
            return "I1: gumballs must be >= 0";
        }
        if ((machine.getState() == GumballMachine.State.SOLD_OUT)
                != (machine.getGumballs() == 0)) {
            return "I2: SOLD_OUT iff gumballs == 0";
        }
        if (machine.hasCoin() != (machine.getState() == GumballMachine.State.READY)) {
            return "I3: hasCoin iff state == READY";
        }
        return null;
    }

    private String formatViolation(int initial, List<Event> sequence,
                                   GumballMachine machine, String violation) {
        return "initial=" + initial + ", sequence=" + sequence + ", " + violation
                + ", state=" + machine.getState()
                + ", gumballs=" + machine.getGumballs()
                + ", hasCoin=" + machine.hasCoin();
    }
}
