package com.fongmi.android.tv.line;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class EwmaTest {

    @Test
    public void firstSampleWins() {
        assertEquals(1000, Ewma.update(0, 1000, 0.6));
    }

    @Test
    public void appliesWeight() {
        assertEquals(1600, Ewma.update(1000, 2000, 0.6));
    }

    @Test
    public void ignoresEmptySample() {
        assertEquals(1000, Ewma.update(1000, 0, 0.6));
    }

    @Test
    public void clampsWeight() {
        assertEquals(2000, Ewma.update(1000, 2000, 5));
        assertEquals(1000, Ewma.update(1000, 2000, -1));
    }
}
