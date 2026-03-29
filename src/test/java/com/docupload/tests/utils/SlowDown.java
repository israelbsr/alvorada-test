package com.docupload.tests.utils;

/**
 * SlowDown — inserts a configurable pause after each UI action so that a
 * human observer can follow what the test is doing when Chrome runs in
 * headed (visible) mode.
 */
public final class SlowDown {

    public static final int DELAY_MS;

    static {
        boolean headed = "false".equalsIgnoreCase(System.getProperty("headless", "false"));
        int defaultDelay = headed ? 800 : 0;
        String override  = System.getProperty("step.delay.ms");
        DELAY_MS = (override != null) ? Integer.parseInt(override.trim()) : defaultDelay;
    }

    private SlowDown() {}

    /**
     * Sleeps for {@link #DELAY_MS} milliseconds.
     * In headless / CI mode this is a no-op (0 ms).
     */
    public static void step() {
        if (DELAY_MS > 0) {
            try {
                Thread.sleep(DELAY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Sleeps for a custom number of milliseconds regardless of the global
     * setting — useful for "longer" pauses (like after a page transition).
     */
    public static void millis(int ms) {
        if (ms > 0) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
