package com.example.vcam;

import org.junit.Test;
import static org.junit.Assert.*;

public class SessionSlotTest {
    @Test public void replacingSessionInvalidatesOldOwner() {
        Object a = new Object(), b = new Object();
        SessionSlot<Object> slot = new SessionSlot<>(a);
        assertTrue(slot.owns(a));
        assertSame(a, slot.replace(b));
        assertFalse(slot.owns(a));
        assertTrue(slot.owns(b));
        assertSame(b, slot.current());
    }
    @Test public void staleOwnerCannotClearCurrentSession() {
        Object a = new Object(), b = new Object();
        SessionSlot<Object> slot = new SessionSlot<>(a);
        slot.replace(b);
        assertFalse(slot.clearIfOwner(a));
        assertSame(b, slot.current());
        assertTrue(slot.clearIfOwner(b));
        assertNull(slot.current());
    }
}
