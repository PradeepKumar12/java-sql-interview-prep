package java8.optional;

import java.util.Optional;

/*
 * Problem: Show the eager and lazy fallback evaluation of Optional defaults.
 * Approach: Count fallback creation for present and empty Optionals.
 * Time: O(1) per selection, plus the cost of constructing a fallback.
 * Space: O(1) auxiliary.
 */
public class P042_OrElseVsOrElseGet {
    private P042_OrElseVsOrElseGet() {
    }

    private static String createFallback(int[] callCount) {
        callCount[0]++;
        return "Guest";
    }

    public static void main(String[] args) {
        Optional<String> present = Optional.of("Ravi");
        Optional<String> empty = Optional.empty();
        Optional<String> nullableValue = Optional.ofNullable(null);
        int[] presentOrElseCalls = {0};
        int[] presentOrElseGetCalls = {0};
        int[] emptyOrElseCalls = {0};
        int[] emptyOrElseGetCalls = {0};

        String presentWithOrElse = present.orElse(createFallback(presentOrElseCalls));
        String presentWithOrElseGet = present.orElseGet(
                () -> createFallback(presentOrElseGetCalls));
        String emptyWithOrElse = empty.orElse(createFallback(emptyOrElseCalls));
        String emptyWithOrElseGet = empty.orElseGet(
                () -> createFallback(emptyOrElseGetCalls));

        if (!"Ravi".equals(presentWithOrElse)
                || !"Ravi".equals(presentWithOrElseGet)
                || !"Guest".equals(emptyWithOrElse)
                || !"Guest".equals(emptyWithOrElseGet)
                || presentOrElseCalls[0] != 1
                || presentOrElseGetCalls[0] != 0
                || emptyOrElseCalls[0] != 1
                || emptyOrElseGetCalls[0] != 1
                || nullableValue.isPresent()) {
            throw new AssertionError("orElse/orElseGet evaluation behavior failed");
        }

        System.out.println("Present with orElse: " + presentWithOrElse
                + " (fallback calls: " + presentOrElseCalls[0] + ")");
        System.out.println("Present with orElseGet: " + presentWithOrElseGet
                + " (fallback calls: " + presentOrElseGetCalls[0] + ")");
        System.out.println("Empty with orElse: " + emptyWithOrElse
                + " (fallback calls: " + emptyOrElseCalls[0] + ")");
        System.out.println("Empty with orElseGet: " + emptyWithOrElseGet
                + " (fallback calls: " + emptyOrElseGetCalls[0] + ")");
        System.out.println("Null value wrapped with ofNullable: " + nullableValue);
    }
}
