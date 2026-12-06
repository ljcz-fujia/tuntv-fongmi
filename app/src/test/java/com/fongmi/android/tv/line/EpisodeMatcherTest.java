package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.List;

public class EpisodeMatcherTest {

    private static final List<EpisodeRef> SERIES = List.of(
            new EpisodeRef("第01集", 1),
            new EpisodeRef("第02集", 2),
            new EpisodeRef("第12集", 12)
    );

    @Test
    public void matchesExactName() {
        assertEquals(2, EpisodeMatcher.find(SERIES, "第12集", -1));
    }

    @Test
    public void matchesNumber() {
        assertEquals(1, EpisodeMatcher.find(SERIES, "12", 2));
    }

    @Test
    public void matchesContainedName() {
        assertEquals(2, EpisodeMatcher.find(SERIES, "12", -1));
    }

    @Test
    public void missingEpisodeIsRejected() {
        assertEquals(-1, EpisodeMatcher.find(SERIES, "第20集", 20));
    }

    @Test
    public void singleEpisodeMovieFallsBack() {
        List<EpisodeRef> movie = List.of(new EpisodeRef("正片", 0));
        assertEquals(0, EpisodeMatcher.find(movie, "", -1));
    }
}
