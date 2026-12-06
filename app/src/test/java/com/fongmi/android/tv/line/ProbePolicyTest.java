package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ProbePolicyTest {

    @Test
    public void httpIsProbeable() {
        ProbePolicy.Classification result = ProbePolicy.classify("https://cdn.example.com/a.m3u8", 0, false);
        assertTrue(result.probeable());
        assertEquals(LineStatus.OK, result.status());
    }

    @Test
    public void parseNeededIsUnsupported() {
        ProbePolicy.Classification result = ProbePolicy.classify("https://cdn.example.com/a.m3u8", 1, false);
        assertFalse(result.probeable());
        assertEquals(LineStatus.UNSUPPORTED, result.status());
        assertEquals("需解析", result.note());
    }

    @Test
    public void panIsSkipped() {
        ProbePolicy.Classification result = ProbePolicy.classify("https://pan.quark.cn/s/abc", 0, false);
        assertFalse(result.probeable());
        assertEquals(LineStatus.SKIP, result.status());
        assertEquals("网盘", result.note());
    }

    @Test
    public void nonHttpProtocolIsUnsupported() {
        ProbePolicy.Classification result = ProbePolicy.classify("rtmp://live.example.com/tv", 0, false);
        assertFalse(result.probeable());
        assertEquals(LineStatus.UNSUPPORTED, result.status());
    }

    @Test
 public void drmIsUnsupported() {
        ProbePolicy.Classification result = ProbePolicy.classify("https://cdn.example.com/a.mpd", 0, true);
        assertFalse(result.probeable());
        assertEquals("DRM", result.note());
    }

    @Test
    public void emptyUrlFails() {
        ProbePolicy.Classification result = ProbePolicy.classify("", 0, false);
        assertFalse(result.probeable());
        assertEquals(LineStatus.FAILED, result.status());
    }
}
