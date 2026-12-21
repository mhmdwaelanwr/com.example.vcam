package com.example.vcam;

/** Close independent resources even when a previous resource is already invalid. */
final class ResourceCleanup {
    interface ErrorReporter { void report(RuntimeException error); }
    static void run(ErrorReporter reporter, Runnable... actions) {
        for (Runnable action : actions) {
            if (action == null) continue;
            try { action.run(); }
            catch (RuntimeException error) { reporter.report(error); }
        }
    }
    private ResourceCleanup() {}
}
