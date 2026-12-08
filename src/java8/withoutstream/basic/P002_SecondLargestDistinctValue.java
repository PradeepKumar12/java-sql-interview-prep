package java8.withoutstream.basic;

import java.util.Optional;

/*
 * Problem: Find the second-largest distinct integer in a single pass.
 * Approach: Maintain the largest and second-largest values; update both in one traversal.
 * Time: O(n), where n is the array length.
 * Space: O(1) auxiliary space.
 */
public class P002_SecondLargestDistinctValue {

    public static Optional<Integer> findSecondLargestDistinct(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("Array must not be null");
        }

        Integer largest = null;
        Integer secondLargest = null;

        for (int value : values) {
            if (largest == null || value > largest) {
                secondLargest = largest;
                largest = value;
            } else if (value < largest
                    && (secondLargest == null || value > secondLargest)) {
                secondLargest = value;
            }
        }

        return Optional.ofNullable(secondLargest);
    }

    private static void verify(int[] values, Integer expected) {
        Optional<Integer> actual = findSecondLargestDistinct(values);
        if ((expected == null && actual.isPresent())
                || (expected != null
                    && (!actual.isPresent() || actual.get().intValue() != expected.intValue()))) {
            throw new AssertionError("Unexpected second-largest result");
        }
    }

    public static void main(String[] args) {
        verify(new int[] {8, 3, 8, 5}, Integer.valueOf(5));
        verify(new int[] {}, null);
        verify(new int[] {7}, null);
        verify(new int[] {4, 4, 4}, null);
        verify(new int[] {-9, -3, -7}, Integer.valueOf(-7));
        verify(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE,
                           Integer.MIN_VALUE}, Integer.valueOf(Integer.MIN_VALUE));

        try {
            findSecondLargestDistinct(null);
            throw new AssertionError("Null input should be rejected");
        } catch (IllegalArgumentException expected) {
            // Explicit null validation is verified.
        }

        Optional<Integer> sampleResult =
                findSecondLargestDistinct(new int[] {8, 3, 8, 5});
        System.out.println("[8, 3, 8, 5]: "
                + (sampleResult.isPresent() ? sampleResult.get().toString() : "not found"));
        System.out.println("[4, 4, 4]: " + findSecondLargestDistinct(new int[] {4, 4, 4}));
    }
}
