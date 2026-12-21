package com.example.vcam;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.io.IOException;
import static org.junit.Assert.*;
public class DecodeGuardsTest {
    @Test public void missingVideoTrackIsRejected() throws Exception {
        try { DecodeGuards.requireTrack(-1); fail("Expected IOException"); }
        catch (IOException expected) { assertTrue(expected.getMessage().contains("video")); }
        assertEquals(0, DecodeGuards.requireTrack(0));
    }
    @Test public void emptyOutputIsReleasedWithoutRendering() {
        List<Boolean> rendered = new ArrayList<>();
        DecodeGuards.withOutput(() -> false, rendered::add);
        assertEquals(Arrays.asList(false), rendered);
    }
    @Test public void processingFailureStillReleasesOutput() {
        List<Boolean> rendered = new ArrayList<>();
        try { DecodeGuards.withOutput(() -> {throw new IllegalStateException("decode");}, rendered::add); fail(); }
        catch (IllegalStateException expected) { assertEquals("decode", expected.getMessage()); }
        assertEquals(Arrays.asList(false), rendered);
    }
    @Test public void successfulOutputUsesRequestedRenderMode() {
        List<Boolean> rendered = new ArrayList<>();
        DecodeGuards.withOutput(() -> true, rendered::add);
        assertEquals(Arrays.asList(true), rendered);
    }
    @Test public void registrationsAreUniquePerClass() {
        DecodeGuards.ClassRegistry registry = new DecodeGuards.ClassRegistry();
        assertTrue(registry.claim(String.class));
        assertFalse(registry.claim(String.class));
        assertTrue(registry.claim(Integer.class));
        assertTrue(new DecodeGuards.ClassRegistry().claim(String.class));
    }
}
