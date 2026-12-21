package com.example.vcam;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class ResourceCleanupTest {
    @Test public void failedCleanupDoesNotPreventOtherResourcesFromClosing() {
        List<String> events = new ArrayList<>();
        List<RuntimeException> errors = new ArrayList<>();
        ResourceCleanup.run(errors::add,
                () -> { events.add("first"); throw new IllegalStateException("bad state"); },
                () -> events.add("second"),
                null,
                () -> events.add("third"));
        assertEquals(Arrays.asList("first", "second", "third"), events);
        assertEquals(1, errors.size());
        assertEquals("bad state", errors.get(0).getMessage());
    }
    @Test public void successfulCleanupDoesNotReportErrors() {
        List<RuntimeException> errors = new ArrayList<>();
        ResourceCleanup.run(errors::add, () -> {}, null);
        assertTrue(errors.isEmpty());
    }
}
