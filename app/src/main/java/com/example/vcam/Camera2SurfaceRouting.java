package com.example.vcam;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Tracks each ImageReader output independently; compressed/RAW readers stay native. */
final class Camera2SurfaceRouting<S> {
    private static final int YUV_420_888 = 35;
    private final Map<S, Integer> formats = new WeakHashMap<>();

    synchronized void register(S surface, int format) {
        if (surface != null) formats.put(surface, format);
    }

    synchronized boolean isVideoReader(S surface) {
        Integer format = formats.get(surface);
        return format != null && format == YUV_420_888;
    }

    synchronized boolean keepNative(S surface) {
        Integer format = formats.get(surface);
        return format != null && format != YUV_420_888;
    }

    synchronized List<S> sessionTargets(List<S> original, S virtual) {
        LinkedHashSet<S> targets = new LinkedHashSet<>();
        for (S surface : original) {
            targets.add(keepNative(surface) ? surface : virtual);
        }
        return new ArrayList<>(targets);
    }
}
