package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class TitleNormalizerTest {

    @Test
    public void mergesTraditionalSimplifiedAndSeasonSpelling() {
        assertEquals(TitleNormalizer.normalize("庆余年 第二季"), TitleNormalizer.normalize("慶餘年 Season 2"));
        assertEquals(TitleNormalizer.normalize("庆余年 第二季"), TitleNormalizer.normalize("庆余年S2"));
    }

    @Test
    public void dropsEditionAndPunctuation() {
        assertEquals(TitleNormalizer.normalize("三体"), TitleNormalizer.normalize("三体（完整版）"));
        assertEquals(TitleNormalizer.normalize("Spider-Man"), TitleNormalizer.normalize("Spider Man 高清"));
    }

    @Test
    public void keepsDifferentSeasonsApart() {
        assertNotEquals(TitleNormalizer.normalize("庆余年 第一季"), TitleNormalizer.normalize("庆余年 第二季"));
    }

    @Test
    public void keyIncludesKnownYear() {
        assertEquals("庆余年|2019", TitleNormalizer.key("庆余年(2019)", ""));
        assertEquals("庆余年|2019", TitleNormalizer.key("庆余年", "2019年"));
        assertEquals("庆余年", TitleNormalizer.key("庆余年", "未知"));
    }

    @Test
    public void extractsYearFromTitle() {
        assertEquals("2024", TitleNormalizer.yearOf("庆余年 第二季 (2024)"));
        assertEquals("", TitleNormalizer.yearOf("庆余年"));
    }
}
