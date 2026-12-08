package java8.withoutstream.basic;

import java.util.HashSet;
import java.util.OptionalInt;
import java.util.Set;

/*
 * Problem: Return the first integer whose second occurrence is encountered left to right.
 * Approach: Add values to a hash set and return immediately on the first set collision.
 * Time: O(n) expected time.
 * Space: O(n) additional set storage.
 */
public class P020_FirstDuplicate {

    public static OptionalInt findFirstDuplicate(int[] values) {
        if (values == null) {
            return OptionalInt.empty();
        }

        Set<Integer> seen = new HashSet<Integer>();
        for (int value : values) {
            if (!seen.add(value)) {
                return OptionalInt.of(value);
            }
        }
        return OptionalInt.empty();
    }

    private static void verify(int[] values, int expected) {
        OptionalInt actual = findFirstDuplicate(values);
        if (!actual.isPresent() || actual.getAsInt() != expected) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }

    private static void verifyAbsent(int[] values) {
        OptionalInt actual = findFirstDuplicate(values);
        if (actual.isPresent()) {
            throw new AssertionError("Expected no duplicate but got " + actual.getAsInt());
        }
    }

    public static void main(String[] args) {
        verify(new int[] {4, 7, 4, 7}, 4);
        verify(new int[] {8, 8}, 8);
        verify(new int[] {-4, -4}, -4);
        verifyAbsent(new int[] {});
        verifyAbsent(null);
        verifyAbsent(new int[] {1, 2, 3, 4});

        System.out.println("First duplicate in [4,7,4,7]: " +
                findFirstDuplicate(new int[] {4, 7, 4, 7}).getAsInt());
        System.out.println("Edge cases: null, empty, no duplicate, immediate/negative duplicate passed");
    }
}
