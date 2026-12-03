package lmstmyh.ruleroulette.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuardTest {

    @Test
    void tpsGuardTripsOnlyAfterSustainedLoad() {
        TpsGuard guard = new TpsGuard(40.0D, 5);
        for (int i = 0; i < 4; i++) {
            assertFalse(guard.sample(80.0D));
        }
        assertTrue(guard.sample(80.0D));
    }

    @Test
    void tpsGuardRecoversOnHealthySamples() {
        TpsGuard guard = new TpsGuard(40.0D, 3);
        guard.sample(80.0D);
        guard.sample(80.0D);
        guard.sample(10.0D);
        assertFalse(guard.sample(80.0D));
        assertTrue(guard.sample(80.0D));
    }

    @Test
    void spawnBudgetCapsAtLimit() {
        SpawnBudget budget = new SpawnBudget(10);
        assertTrue(budget.tryConsume(4));
        assertTrue(budget.tryConsume(6));
        assertFalse(budget.tryConsume(1));
        budget.reset();
        assertTrue(budget.tryConsume(10));
        assertFalse(budget.tryConsume(1));
    }
}
