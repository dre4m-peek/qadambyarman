package org.junit.jupiter.api;

import java.util.Objects;

/** Minimal stand-in for the few JUnit 5 assertions used in our tests (shim for sandbox verification only). */
public final class Assertions {
    private Assertions() {}

    public static void assertEquals(double expected, double actual, double delta) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    public static void assertEquals(long expected, long actual) {
        if (expected != actual) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected " + expected + " but was " + actual);
        }
    }

    public static void assertNull(Object actual) {
        if (actual != null) {
            throw new AssertionError("expected null but was <" + actual + ">");
        }
    }

    public static void assertNotEquals(Object unexpected, Object actual) {
        if (java.util.Objects.equals(unexpected, actual)) {
            throw new AssertionError("expected not equal to <" + unexpected + ">");
        }
    }

    public static void assertTrue(boolean condition) {
        if (!condition) throw new AssertionError("expected true");
    }

    public static void assertFalse(boolean condition) {
        if (condition) throw new AssertionError("expected false");
    }

    public interface Executable { void execute() throws Throwable; }

    public static <T extends Throwable> T assertThrows(Class<T> type, Executable executable) {
        try {
            executable.execute();
        } catch (Throwable t) {
            if (type.isInstance(t)) return type.cast(t);
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + t);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
