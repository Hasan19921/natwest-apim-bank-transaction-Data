package com.natwest.banking;

import java.math.BigDecimal;
import java.util.Objects;

public final class Assertions {
    private Assertions() { }

    public static void assertEquals(Object expected, Object actual) {
        if (expected instanceof BigDecimal e && actual instanceof BigDecimal a) {
            if (e.compareTo(a) != 0) throw new AssertionError("Expected " + e + " but was " + a);
            return;
        }
        if (!Objects.equals(expected, actual)) throw new AssertionError("Expected " + expected + " but was " + actual);
    }

    public static void assertTrue(boolean condition) {
        if (!condition) throw new AssertionError("Expected condition to be true");
    }

    public static <T extends Throwable> T assertThrows(Class<T> type, Runnable action) {
        try { action.run(); }
        catch (Throwable error) {
            if (type.isInstance(error)) return type.cast(error);
            throw new AssertionError("Expected " + type.getSimpleName() + " but was " + error.getClass().getSimpleName(), error);
        }
        throw new AssertionError("Expected " + type.getSimpleName() + " to be thrown");
    }
}
