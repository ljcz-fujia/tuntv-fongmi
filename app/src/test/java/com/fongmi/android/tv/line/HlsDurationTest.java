package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HlsDurationTest {

    @Test
    public void sumsMediaPlaylistDurations() {
        String playlist = "#EXTM3U\n#EXTINF:10.0,\nseg1.ts\n#EXTINF:10.5,\nseg2.ts\n#EXT-X-ENDLIST\n";
        assertEquals(20500, HlsDuration.parseMillis(playlist));
    }

    @Test
    public void masterPlaylistHasNoDuration() {
        String master = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=800000\nlow.m3u8\n";
        assertEquals(-1, HlsDuration.parseMillis(master));
    }

    @Test
    public void flagsClipsAgainstMedian() {
        assertTrue(HlsDuration.suspicious(120_000, 3_600_000));
        assertFalse(HlsDuration.suspicious(3_000_000, 3_600_000));
        assertFalse(HlsDuration.suspicious(-1, 3_600_000));
    }
}
