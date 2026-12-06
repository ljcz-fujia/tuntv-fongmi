package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class LineBoardTest {

    private static LineBoard.Entry entry(String key, int confidence, long rate, boolean blocked) {
        return new LineBoard.Entry(key, "site", key, "ep", confidence, LineStatus.OK, true, blocked, rate, 30, 1, "");
    }

    @Test
    public void reProbeReplacesRow() {
        LineBoard board = new LineBoard();
        board.upsert(entry("a", 90, 100, false));
        board.upsert(entry("a", 90, 900, false));
        assertEquals(1, board.size());
        assertEquals(900, board.entries().iterator().next().rate());
    }

    @Test
    public void ranksEligibleByRate() {
        LineBoard board = new LineBoard();
        board.upsert(entry("slow", 90, 100, false));
        board.upsert(entry("fast", 90, 900, false));
        assertEquals("fast", board.ranked().get(0).key());
        assertNotNull(board.best());
    }

    @Test
    public void lowConfidenceHasNoBest() {
        LineBoard board = new LineBoard();
        board.upsert(entry("low", 60, 900, false));
        assertNull(board.best());
    }

    @Test
    public void healthyCountsOnlyFastUnblocked() {
        LineBoard board = new LineBoard();
        board.upsert(entry("a", 90, 3_000_000, false));
        board.upsert(entry("b", 90, 3_000_000, false));
        board.upsert(entry("c", 90, 3_000_000, false));
        board.upsert(entry("d", 90, 3_000_000, true));
        assertEquals(3, board.healthy(2_000_000));
    }
}
