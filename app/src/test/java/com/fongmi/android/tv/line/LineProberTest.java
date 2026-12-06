package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Map;

public class LineProberTest {

    private static ProbeRequest request(String url) {
        return new ProbeRequest(url, Map.of(), 512L * 1024L, 3000);
    }

    @Test
    public void measuresDirectMedia() {
        FakeFetcher fetcher = new FakeFetcher().on("https://cdn.example.com/a.mp4",
                new FetchResult(200, 40, 240, 512_000, "", "https://cdn.example.com/a.mp4", "video/mp4", null));
        ProbeOutcome outcome = new LineProber(fetcher).probe(request("https://cdn.example.com/a.mp4"), 0, false);
        assertTrue(outcome.ok());
        assertEquals(2_560_000, outcome.bytesPerSec());
        assertEquals(1, fetcher.requests().size());
    }

    @Test
    public void followsMasterAndMediaPlaylist() {
        FakeFetcher fetcher = new FakeFetcher()
                .on("https://cdn.example.com/master.m3u8", new FetchResult(200, 20, 40, 120, "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=800000\n720p/index.m3u8\n", "https://cdn.example.com/master.m3u8", "application/vnd.apple.mpegurl", null))
                .on("https://cdn.example.com/720p/index.m3u8", new FetchResult(200, 20, 40, 140, "#EXTM3U\n#EXTINF:10,\nseg-1.ts\n#EXTINF:10,\nseg-2.ts\n", "https://cdn.example.com/720p/index.m3u8", "application/vnd.apple.mpegurl", null))
                .on("https://cdn.example.com/720p/seg-1.ts", new FetchResult(200, 30, 130, 512_000, "", "https://cdn.example.com/720p/seg-1.ts", "video/mp2t", null));
        ProbeOutcome outcome = new LineProber(fetcher).probe(request("https://cdn.example.com/master.m3u8"), 0, false);
        assertTrue(outcome.ok());
        assertEquals(5_120_000, outcome.bytesPerSec());
        assertEquals(20_000, outcome.hlsDurationMs());
        assertEquals(3, fetcher.requests().size());
    }

    @Test
    public void reportsHttpFailure() {
        FakeFetcher fetcher = new FakeFetcher();
        ProbeOutcome outcome = new LineProber(fetcher).probe(request("https://cdn.example.com/x.mp4"), 0, false);
        assertFalse(outcome.ok());
        assertEquals(LineStatus.FAILED, outcome.status());
        assertEquals("HTTP 404", outcome.note());
    }

    @Test
    public void skipsBeforeNetworkForParseLines() {
        FakeFetcher fetcher = new FakeFetcher();
        ProbeOutcome outcome = new LineProber(fetcher).probe(request("https://cdn.example.com/x"), 1, false);
        assertEquals(LineStatus.UNSUPPORTED, outcome.status());
        assertTrue(fetcher.requests().isEmpty());
    }

    @Test
    public void emptyPlaylistFails() {
        FakeFetcher fetcher = new FakeFetcher().on("https://cdn.example.com/x.m3u8",
                new FetchResult(200, 10, 20, 8, "#EXTM3U\n", "https://cdn.example.com/x.m3u8", "application/vnd.apple.mpegurl", null));
        ProbeOutcome outcome = new LineProber(fetcher).probe(request("https://cdn.example.com/x.m3u8"), 0, false);
        assertFalse(outcome.ok());
        assertEquals("空清单", outcome.note());
    }
}
