package com.example.vcam;

/** Identity-based ownership for consecutive, non-overlapping camera generations. */
final class SessionSlot<T> {
    private volatile T current;
    SessionSlot(T initial) { current = initial; }
    T current() { return current; }
    boolean owns(T candidate) { return candidate != null && current == candidate; }
    synchronized T replace(T next) {
        T previous = current;
        current = next;
        return previous;
    }
    synchronized boolean clearIfOwner(T candidate) {
        if (!owns(candidate)) return false;
        current = null;
        return true;
    }
}
