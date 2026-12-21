package com.mhmdwaelanwr.vstreamlab;
import org.junit.Test;
import static org.junit.Assert.*;
public class FixtureMediaTest {
    @Test public void recognizesSupportedMedia() {
        assertEquals(FixtureMedia.Kind.IMAGE, FixtureMedia.kind("image/jpeg"));
        assertEquals(FixtureMedia.Kind.VIDEO, FixtureMedia.kind("video/mp4"));
        assertEquals(FixtureMedia.Kind.UNKNOWN, FixtureMedia.kind(null));
        assertEquals(FixtureMedia.Kind.UNKNOWN, FixtureMedia.kind("application/pdf"));
    }
    @Test public void boundsTimestampWithinVideo() {
        assertEquals(0L, FixtureMedia.frameTimeUs(-1, 4000));
        assertEquals(500000L, FixtureMedia.frameTimeUs(500, 4000));
        assertEquals(3999000L, FixtureMedia.frameTimeUs(5000, 4000));
        assertEquals(0L, FixtureMedia.frameTimeUs(500, 0));
    }
}
