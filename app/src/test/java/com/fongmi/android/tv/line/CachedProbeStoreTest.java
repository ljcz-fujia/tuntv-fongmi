package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class CachedProbeStoreTest {

    private static final class MemoryCache implements ProbeCache {

        private final Map<String, LineProbe> items = new HashMap<>();

        private String key(String siteKey, String vodId, String flag, String episodeKey) {
            return siteKey + "|" + vodId + "|" + flag + "|" + episodeKey;
        }

        @Override
        public LineProbe find(String siteKey, String vodId, String flag, String episodeKey) {
            return items.get(key(siteKey, vodId, flag, episodeKey));
        }

        @Override
        public void save(LineProbe item) {
            items.put(key(item.siteKey, item.vodId, item.flag, item.episodeKey), item);
        }

        @Override
        public List<LineProbe> findByTitle(String titleKey, String episodeKey) {
            return new ArrayList<>();
        }

        @Override
        public void deleteOlderThan(long before) {
            items.values().removeIf(item -> item.testedAt < before);
        }

        @Override
        public void deleteAll() {
            items.clear();
        }
    }

    private static LineProbe probe(int status, long testedAt) {
        LineProbe probe = new LineProbe("site", "1", "线路一", "第01集");
        probe.status = status;
        probe.testedAt = testedAt;
        probe.bytesPerSec = 1_000_000;
        return probe;
    }

    @Test
    public void freshHitNeedsNoNetwork() {
        MemoryCache cache = new MemoryCache();
        AtomicLong now = new AtomicLong(10_000);
        CachedProbeStore store = new CachedProbeStore(cache, now::get);
        store.save(probe(LineStatus.OK, now.get()));
        assertNotNull(store.getFresh("site", "1", "线路一", "第01集", 5_000, 1_000));
    }

    @Test
    public void successExpiresAfterTtl() {
        MemoryCache cache = new MemoryCache();
        AtomicLong now = new AtomicLong(10_000);
        CachedProbeStore store = new CachedProbeStore(cache, now::get);
        store.save(probe(LineStatus.OK, now.get()));
        now.set(16_000);
        assertNull(store.getFresh("site", "1", "线路一", "第01集", 5_000, 1_000));
        assertNotNull(store.getAny("site", "1", "线路一", "第01集"));
    }

    @Test
    public void failureUsesShortTtl() {
        MemoryCache cache = new MemoryCache();
        AtomicLong now = new AtomicLong(10_000);
        CachedProbeStore store = new CachedProbeStore(cache, now::get);
        store.save(probe(LineStatus.FAILED, now.get()));
        now.set(12_000);
        assertNull(store.getFresh("site", "1", "线路一", "第01集", 5_000, 1_000));
    }

    @Test
    public void pruneDropsOldRows() {
        MemoryCache cache = new MemoryCache();
        AtomicLong now = new AtomicLong(100_000);
        CachedProbeStore store = new CachedProbeStore(cache, now::get);
        store.save(probe(LineStatus.OK, 1_000));
        store.prune(5_000, 1_000);
        assertNull(store.getAny("site", "1", "线路一", "第01集"));
    }
}
