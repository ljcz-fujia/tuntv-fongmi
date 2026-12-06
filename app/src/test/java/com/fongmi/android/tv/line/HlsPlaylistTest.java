package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HlsPlaylistTest {

    @Test
    public void recognisesPlaylist() {
        assertTrue(HlsPlaylist.isHls("https://x/a", "application/vnd.apple.mpegurl", ""));
        assertTrue(HlsPlaylist.isHls("https://x/a.m3u8", "", ""));
        assertTrue(HlsPlaylist.isHls("https://x/a", "", "#EXTM3U\n"));
    }

    @Test
    public void masterResolvesVariant() {
        String master = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=800000\n720p/index.m3u8\n";
        assertEquals("https://cdn.example.com/v/720p/index.m3u8", HlsPlaylist.firstPlayable(master, "https://cdn.example.com/v/master.m3u8"));
    }

    @Test
    public void mediaPlaylistResolvesSegment() {
        String media = "#EXTM3U\n#EXTINF:10,\nseg-1.ts\n#EXTINF:10,\nseg-2.ts\n";
        assertEquals("https://cdn.example.com/v/seg-1.ts", HlsPlaylist.firstPlayable(media, "https://cdn.example.com/v/index.m3u8"));
    }

    @Test
    public void absoluteReferenceStays() {
        assertEquals("https://other.example.com/a.ts", HlsPlaylist.firstPlayable("#EXTM3U\nhttps://other.example.com/a.ts", "https://cdn.example.com/v/index.m3u8"));
    }
}
