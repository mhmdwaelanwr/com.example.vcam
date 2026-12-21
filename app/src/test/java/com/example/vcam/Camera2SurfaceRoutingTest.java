package com.example.vcam;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.*;

public class Camera2SurfaceRoutingTest {
    @Test public void jpegAndRawNeverRouteToVideoDecoder() {
        Camera2SurfaceRouting<Object> routing = new Camera2SurfaceRouting<>();
        Object jpeg = new Object(), yuv = new Object(), raw = new Object();
        routing.register(jpeg, 256);
        routing.register(yuv, 35);
        routing.register(raw, 32);
        assertTrue(routing.keepNative(jpeg));
        assertTrue(routing.keepNative(raw));
        assertFalse(routing.keepNative(yuv));
        assertTrue(routing.isVideoReader(yuv));
        assertFalse(routing.isVideoReader(jpeg));
        assertFalse(routing.isVideoReader(raw));
        assertFalse(routing.isVideoReader(new Object()));
    }

    @Test public void mixedSessionPreservesNativeTargetsAndDeduplicatesPreview() {
        Camera2SurfaceRouting<Object> routing = new Camera2SurfaceRouting<>();
        Object jpeg = new Object(), preview = new Object(), secondPreview = new Object(), virtual = new Object();
        routing.register(jpeg, 256);
        assertEquals(Arrays.asList(virtual, jpeg),
                routing.sessionTargets(Arrays.asList(preview, jpeg, secondPreview), virtual));
        assertEquals(Collections.singletonList(jpeg),
                routing.sessionTargets(Collections.singletonList(jpeg), virtual));
        assertEquals(Collections.singletonList(virtual),
                routing.sessionTargets(Arrays.asList(preview, secondPreview), virtual));
        assertTrue(routing.sessionTargets(Collections.emptyList(), virtual).isEmpty());
    }

    @Test public void independentReadersDoNotOverwriteEachOther() {
        Camera2SurfaceRouting<Object> routing = new Camera2SurfaceRouting<>();
        Object jpeg = new Object(), yuv = new Object();
        routing.register(jpeg, 256);
        routing.register(yuv, 35);
        assertTrue(routing.keepNative(jpeg));
        assertFalse(routing.keepNative(yuv));
        assertTrue(routing.isVideoReader(yuv));
        assertFalse(routing.isVideoReader(jpeg));
    }
}
