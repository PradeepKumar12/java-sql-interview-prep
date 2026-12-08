package java8.corejava;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * Problem: Record initialization order and virtual dispatch during construction.
 * Approach: A superclass constructor invokes an override whose subclass field is not initialized yet.
 * Time: O(n) to create a trace containing n events.
 * Space: O(n) cumulative trace storage.
 */
public class P026_InitializationDispatchTrace {
    private static final List<String> TRACE = new ArrayList<String>();

    private static class Parent {
        static {
            TRACE.add("Parent static initializer");
        }

        {
            TRACE.add("Parent instance initializer");
        }

        Parent(String label) {
            TRACE.add("Parent constructor: " + label);
            describeDuringConstruction();
        }

        protected void describeDuringConstruction() {
            TRACE.add("Parent implementation");
        }
    }

    private static final class Child extends Parent {
        private String childState = initializeChildState();

        private String initializeChildState() {
            TRACE.add("Child instance initializer");
            return "initialized";
        }

        Child(String label) {
            super(label);
            TRACE.add("Child constructor: " + label);
        }

        @Override
        protected void describeDuringConstruction() {
            TRACE.add("Child override sees childState=" + childState);
        }
    }

    public static List<String> getTrace() {
        return Collections.unmodifiableList(new ArrayList<String>(TRACE));
    }

    private static void assertTrace(List<String> actual, String... expected) {
        if (actual.size() != expected.length) {
            throw new AssertionError("Expected " + expected.length + " trace events but got " + actual);
        }
        for (int i = 0; i < expected.length; i++) {
            if (!expected[i].equals(actual.get(i))) {
                throw new AssertionError("Unexpected event at index " + i + ": " + actual);
            }
        }
    }

    public static void main(String[] args) {
        new Child("child");
        List<String> firstTrace = getTrace();
        assertTrace(firstTrace,
                "Parent static initializer",
                "Parent instance initializer",
                "Parent constructor: child",
                "Child override sees childState=null",
                "Child instance initializer",
                "Child constructor: child");

        new Child("second");
        List<String> completeTrace = getTrace();
        if (completeTrace.size() != 11
                || !"Parent instance initializer".equals(completeTrace.get(6))
                || !"Child override sees childState=null".equals(completeTrace.get(8))
                || !"Child constructor: second".equals(completeTrace.get(10))) {
            throw new AssertionError("Repeated construction must append events without repeating static setup: "
                    + completeTrace);
        }

        System.out.println("First construction: " + firstTrace);
        System.out.println("Repeated construction: " + completeTrace);
        System.out.println("Static-once, superclass/subclass initialization order, and constructor dispatch passed");
    }
}
