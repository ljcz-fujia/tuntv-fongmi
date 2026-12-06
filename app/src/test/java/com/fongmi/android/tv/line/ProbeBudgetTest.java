package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

public class ProbeBudgetTest {

    @Test
    public void stopsAtLimit() {
        AtomicLong now = new AtomicLong();
        ProbeBudget budget = new ProbeBudget(new ProbeBudget.Limits(2, 2, 1000, 60_000), now::get);
        assertTrue(budget.canDetail());
        budget.usedDetail();
        budget.usedDetail();
        assertFalse(budget.canDetail());
        assertTrue(budget.canProbe());
        budget.usedProbe(400);
        budget.usedProbe(400);
        assertFalse(budget.canProbe());
        assertEquals(2, budget.details());
        assertEquals(800, budget.bytes());
    }

    @Test
    public void expiresOnClock() {
        AtomicLong now = new AtomicLong();
        ProbeBudget budget = new ProbeBudget(new ProbeBudget.Limits(10, 10, 1000, 5_000), now::get);
        assertTrue(budget.canDetail());
        now.set(5_000_000_000L);
        assertTrue(budget.expired());
        assertFalse(budget.canDetail());
    }

    @Test
    public void satisfactionNeedsThreshold() {
        ProbeBudget budget = new ProbeBudget();
        assertTrue(budget.satisfied(3, 2_000_000));
        assertFalse(budget.satisfied(3, 0));
    }
}
