package com.docupload.tests.utils;

import com.aventstack.extentreports.ExtentTest;

/**
 * TestLogger — thread-safe bridge between page-object action methods and the
 * currently running ExtentTest node.
 */
public final class TestLogger {

    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private TestLogger() {}

    /** Called by ExtentReportListener — do not call from test code. */
    public static void setCurrentTest(ExtentTest test) {
        CURRENT_TEST.set(test);
    }

    /** Returns the ExtentTest node for the calling thread (may be null). */
    public static ExtentTest getCurrentTest() {
        return CURRENT_TEST.get();
    }

    /**
     * Appends a step entry (info level) to the current test node.
     * Safe to call even when no test is active — the call is silently ignored.
     *
     * @param message plain-text or HTML message describing the step
     */
    public static void step(String message) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.info("<b>&#9658; Step:</b> " + message);
        }
    }

    /**
     * Appends a plain info entry (no "Step:" prefix) — useful for context
     * messages such as "Processing complete" or "Navigated to upload section".
     */
    public static void info(String message) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.info(message);
        }
    }
}
