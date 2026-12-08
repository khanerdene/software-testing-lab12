package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {


    @Test
    void constructorsPreserveInitialStateAndValidation() {
        GumballMachine empty = new GumballMachine(0);
        assertEquals(GumballMachine.State.SOLD_OUT, empty.getState());

        GumballMachine stocked = new GumballMachine(2);
        assertEquals(GumballMachine.State.IDLE, stocked.getState());

        assertThrows(IllegalArgumentException.class, () -> new GumballMachine(-1));
    }
    
    @Test
    void idleInsertCoinMovesToReady() {
        GumballMachine machine = new GumballMachine(2);


        assertTrue(machine.insertCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
    }

    @Test
    void idleEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(2);

        assertFalse(machine.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
    }

    @Test
    void idleTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(2);

        assertFalse(machine.turnCrank());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(2, machine.getGumballs());
    }

    @Test
    void readyInsertCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        assertFalse(machine.insertCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
    }

    @Test
    void readyEjectCoinMovesToIdle() {
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        assertTrue(machine.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
    }

    @Test
    void readyTurnCrankWithStockLeftMovesToIdle() {
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        assertTrue(machine.turnCrank());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(1, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
        assertFalse(machine.hasCoin());
    }

    @Test
    void readyTurnCrankOnLastGumballMovesToSoldOutAndClearsCoin() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();

        assertTrue(machine.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
        assertFalse(machine.hasCoin());
    }

    @Test
    void soldOutInsertCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.insertCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
    }

    @Test
    void soldOutEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.ejectCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
    }

    @Test
    void soldOutTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
    }

    @Test
    void refillMovesSoldOutToIdleWhenAmountIsPositive() {
        GumballMachine machine = new GumballMachine(0);

        assertTrue(machine.refill(3));
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
    }

    @Test
    void refillWhileIdleKeepsStateAndAddsStock() {
        GumballMachine idle = new GumballMachine(1);
        assertTrue(idle.refill(2));
        assertEquals(GumballMachine.State.IDLE, idle.getState());
        assertEquals(3, idle.getGumballs());
    }

    @Test
    void refillWhileReadyKeepsStateAndAddsStock() {
        GumballMachine ready = new GumballMachine(1);
        ready.insertCoin();
        assertTrue(ready.refill(2));
        assertEquals(GumballMachine.State.READY, ready.getState());
        assertTrue(ready.hasCoin());
        assertEquals(3, ready.getGumballs());
    }

    @Test
    void refillWithNonPositiveAmountIsIgnored() {
        GumballMachine machine = new GumballMachine(1);

        assertFalse(machine.refill(0));
        assertFalse(machine.refill(-1));
        assertEquals(1, machine.getGumballs());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
    }
}
