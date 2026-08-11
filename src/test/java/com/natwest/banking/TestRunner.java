package com.natwest.banking;

import java.lang.reflect.Method;
import java.util.List;

public final class TestRunner {
    private TestRunner() { }

    public static void run(List<Class<?>> testClasses) throws Exception {
        int passed = 0;
        int failed = 0;
        for (Class<?> testClass : testClasses) {
            Object instance = testClass.getDeclaredConstructor().newInstance();
            for (Method method : testClass.getDeclaredMethods()) {
                if (!method.isAnnotationPresent(Test.class)) continue;
                try {
                    method.invoke(instance);
                    passed++;
                    System.out.println("PASS " + testClass.getSimpleName() + "." + method.getName());
                } catch (java.lang.reflect.InvocationTargetException error) {
                    failed++;
                    System.err.println("FAIL " + testClass.getSimpleName() + "." + method.getName());
                    error.getCause().printStackTrace(System.err);
                }
            }
        }
        System.out.printf("Tests: %d passed, %d failed%n", passed, failed);
        if (failed > 0) throw new AssertionError("Test suite failed");
    }
}
