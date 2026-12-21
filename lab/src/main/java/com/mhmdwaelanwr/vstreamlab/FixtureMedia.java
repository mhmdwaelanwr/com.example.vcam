package com.mhmdwaelanwr.vstreamlab;
final class FixtureMedia {
    enum Kind { IMAGE, VIDEO, UNKNOWN }
    static Kind kind(String mime) {
        if (mime == null) return Kind.UNKNOWN;
        if (mime.startsWith("image/")) return Kind.IMAGE;
        if (mime.startsWith("video/")) return Kind.VIDEO;
        return Kind.UNKNOWN;
    }
    static long frameTimeUs(long positionMs, long durationMs) {
        long last = Math.max(0L, durationMs - 1L);
        return Math.min(Math.min(Math.max(0L, positionMs), last), Long.MAX_VALUE / 1000L) * 1000L;
    }
    private FixtureMedia() {}
}
