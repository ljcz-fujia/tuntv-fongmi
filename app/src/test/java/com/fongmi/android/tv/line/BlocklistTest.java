package com.fongmi.android.tv.line;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class BlocklistTest {

    @Test
    public void keyedBySiteTitleAndFlag() {
        Blocklist list = new Blocklist(List.of(Blocklist.key("a", "1", "线路一")));
        assertTrue(list.contains("a", "1", "线路一"));
        assertFalse(list.contains("a", "1", "线路二"));
        assertFalse(list.contains("b", "1", "线路一"));
    }
}
