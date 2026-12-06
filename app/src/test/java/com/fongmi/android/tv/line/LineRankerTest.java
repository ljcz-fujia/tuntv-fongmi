package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.List;

public class LineRankerTest {

    private static LineRanker.LineScore score(String key, int confidence, int status, boolean episode, boolean blocked, long rate, int ttfb) {
        return new LineRanker.LineScore(key, confidence, status, episode, blocked, rate, ttfb, 0);
    }

    @Test
    public void fastestEligibleLineWins() {
        List<LineRanker.LineScore> ranked = LineRanker.rank(List.of(
                score("slow", 90, LineStatus.OK, true, false, 500_000, 50),
                score("fast", 90, LineStatus.OK, true, false, 2_000_000, 80),
                score("ttfb", 90, LineStatus.OK, true, false, 2_000_000, 30)
        ));
        assertEquals("ttfb", ranked.get(0).key());
        assertEquals("fast", ranked.get(1).key());
    }

    @Test
    public void lowConfidenceNeverAutoSelects() {
        assertNull(LineRanker.best(List.of(score("low", 60, LineStatus.OK, true, false, 5_000_000, 10))));
    }

    @Test
    public void blockedSinksBelowFailures() {
        List<LineRanker.LineScore> ranked = LineRanker.rank(List.of(
                score("blocked", 99, LineStatus.OK, true, true, 5_000_000, 10),
                score("failed", 99, LineStatus.FAILED, true, false, 0, 0)
        ));
        assertEquals("failed", ranked.get(0).key());
        assertEquals("blocked", ranked.get(1).key());
    }

    @Test
    public void unsupportedRanksAboveFailure() {
        List<LineRanker.LineScore> ranked = LineRanker.rank(List.of(
                score("failed", 90, LineStatus.FAILED, true, false, 0, 0),
                score("parse", 90, LineStatus.UNSUPPORTED, true, false, 0, 0)
        ));
        assertEquals("parse", ranked.get(0).key());
    }
}
