package com.example.vcam;

import java.io.IOException;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

final class DecodeGuards {
    interface Work { boolean process(); }
    interface OutputRelease { void release(boolean render); }

    static int requireTrack(int index) throws IOException {
        if (index < 0) throw new IOException("No video track found");
        return index;
    }

    static void withOutput(Work work, OutputRelease release) {
        boolean render = false;
        try {
            render = work.process();
        } finally {
            release.release(render);
        }
    }

    static final class ClassRegistry {
        private final Set<Class<?>> classes = Collections.newSetFromMap(new WeakHashMap<Class<?>, Boolean>());
        synchronized boolean claim(Class<?> type) {
            return type != null && classes.add(type);
        }
    }

    private DecodeGuards() {}
}
