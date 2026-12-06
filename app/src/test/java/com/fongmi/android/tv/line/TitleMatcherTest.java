package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TitleMatcherTest {

    private static TitleMeta meta(String name, String year, String cast, String type) {
        return new TitleMeta(name, year, cast, "", type);
    }

    @Test
    public void exactMetadataScoresFull() {
        int score = TitleMatcher.score(meta("庆余年", "2019", "张若昀 李沁", "国产剧"), meta("庆余年", "2019", "张若昀", "国产剧"), true);
        assertTrue(score >= 95);
        assertTrue(TitleMatcher.isAutoSelectable(score));
    }

    @Test
    public void yearConflictFailsThreshold() {
        int score = TitleMatcher.score(meta("三体", "2024", "张鲁一", "国产剧"), meta("三体", "2019", "张鲁一", "国产剧"), true);
        assertFalse(TitleMatcher.isAutoSelectable(score));
    }

    @Test
    public void missingCastStillReachesThresholdWithEpisode() {
        int score = TitleMatcher.score(meta("庆余年", "2019", "", ""), meta("庆余年", "2019", "", ""), true);
        assertTrue(TitleMatcher.isAutoSelectable(score));
    }

    @Test
    public void titleAndEpisodeAloneAreOnlyPossible() {
        int score = TitleMatcher.score(meta("庆余年", "", "", ""), meta("庆余年", "", "", ""), true);
        assertEquals(65, score);
        assertFalse(TitleMatcher.isAutoSelectable(score));
        assertTrue(TitleMatcher.isPossible(score));
    }

    @Test
    public void missingEpisodeDropsBelowThreshold() {
        int score = TitleMatcher.score(meta("庆余年", "2019", "", ""), meta("庆余年", "2019", "", ""), false);
        assertFalse(TitleMatcher.isAutoSelectable(score));
        assertTrue(TitleMatcher.isPossible(score));
    }

    @Test
    public void unrelatedTitleScoresZero() {
        assertTrue(TitleMatcher.score(meta("三体", "", "", ""), meta("狂飙", "", "", ""), true) == 0);
    }
}
