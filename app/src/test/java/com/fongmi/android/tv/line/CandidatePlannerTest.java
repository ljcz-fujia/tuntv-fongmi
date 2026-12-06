package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class CandidatePlannerTest {

    private static final TitleMeta SEED = new TitleMeta("庆余年", "2019", "张若昀", "", "国产剧");
    private static final List<EpisodeRef> EPS = List.of(new EpisodeRef("第01集", 1), new EpisodeRef("第02集", 2));

    @Test
    public void keepsOnlyMatchingTitleAndEpisode() {
        CandidateInput good = new CandidateInput(new CandidateRef("a", "1", SEED), List.of(new LineRef("线路一", EPS)));
        CandidateInput wrongYear = new CandidateInput(new CandidateRef("b", "2", new TitleMeta("庆余年", "2015", "张若昀", "", "国产剧")), List.of(new LineRef("线路一", EPS)));
        CandidateInput wrongTitle = new CandidateInput(new CandidateRef("c", "3", new TitleMeta("狂飙", "2023", "", "", "")), List.of(new LineRef("线路一", EPS)));
        List<PlannedLine> planned = CandidatePlanner.plan(SEED, "第02集", 2, List.of(good, wrongYear, wrongTitle));
        assertEquals(2, planned.size());
        assertEquals("a", planned.get(0).siteKey());
        assertTrue(planned.get(0).confidence() >= 70);
        assertTrue(planned.get(1).confidence() < planned.get(0).confidence());
    }

    @Test
    public void skipsLinesWithoutTheEpisode() {
        CandidateInput onlyOne = new CandidateInput(new CandidateRef("a", "1", SEED), List.of(new LineRef("线路一", List.of(new EpisodeRef("第01集", 1)))));
        assertTrue(CandidatePlanner.plan(SEED, "第02集", 2, List.of(onlyOne)).isEmpty());
    }

    @Test
    public void singleEpisodeMovieMatches() {
        CandidateInput movie = new CandidateInput(new CandidateRef("a", "1", SEED), List.of(new LineRef("正片", List.of(new EpisodeRef("正片", 0)))));
        assertEquals(1, CandidatePlanner.plan(SEED, "", -1, List.of(movie)).size());
    }

    @Test
    public void medianIgnoresEmptyValues() {
        assertEquals(3000, CandidatePlanner.medianDuration(List.of(1000L, 0L, 3000L, 5000L)));
        assertEquals(-1, CandidatePlanner.medianDuration(List.of()));
    }
}
