package java8.withoutstream.advanced;

/*
 * Problem: Find the median of two sorted arrays in logarithmic time.
 * Precondition: Both inputs are sorted in ascending order.
 * Approach: Partition the shorter array and enforce left-side maximum values
 *           no greater than right-side minimum values. Two empty arrays
 *           have no median and return Double.NaN.
 * Time: O(log(min(m,n))).
 * Space: O(1).
 */
public class P205_MedianOfTwoSortedArrays {
    public static double findMedian(int[] first, int[] second) {
        if (first == null || second == null) {
            return Double.NaN;
        }
        if (first.length == 0 && second.length == 0) {
            return Double.NaN;
        }
        if (first.length > second.length) {
            int[] temporary = first;
            first = second;
            second = temporary;
        }
        long total = (long) first.length + (long) second.length;
        long half = total / 2L;

        // Restrict the search so the matching partition in the second array is legal.
        long minimumPartitionA = Math.max(0L, half - (long) second.length);
        long maximumPartitionA = Math.min((long) first.length, half);
        int low = clampPartition(minimumPartitionA, first.length);
        int high = clampPartition(maximumPartitionA, first.length);
        while (low <= high) {
            int partitionA = low + (high - low) / 2;
            long partitionBValue = half - (long) partitionA;
            int partitionB = clampPartition(partitionBValue, second.length);

            int leftA = partitionA == 0
                    ? Integer.MIN_VALUE : first[partitionA - 1];
            int rightA = partitionA == first.length
                    ? Integer.MAX_VALUE : first[partitionA];
            int leftB = partitionB == 0
                    ? Integer.MIN_VALUE : second[partitionB - 1];
            int rightB = partitionB == second.length
                    ? Integer.MAX_VALUE : second[partitionB];

            if (leftA <= rightB && leftB <= rightA) {
                if ((total & 1L) == 1L) {
                    return (double) Math.min(rightA, rightB);
                }
                long left = (long) Math.max(leftA, leftB);
                long right = (long) Math.min(rightA, rightB);
                return (left + right) / 2.0;
            }
            if (leftA > rightB) {
                high = partitionA - 1;
            } else {
                low = partitionA + 1;
            }
        }
        return Double.NaN;
    }

    private static int clampPartition(long partition, int arrayLength) {
        if (partition < 0L) {
            return 0;
        }
        if (partition > (long) arrayLength) {
            return arrayLength;
        }
        return (int) partition;
    }

    public static void main(String[] args) {
        long syntheticTotal = (long) Integer.MAX_VALUE + (long) Integer.MAX_VALUE;
        long syntheticHalf = syntheticTotal / 2L;
        int syntheticPartitionA = clampPartition(
                Math.min((long) Integer.MAX_VALUE, syntheticHalf),
                Integer.MAX_VALUE);
        int syntheticPartitionB = clampPartition(
                syntheticHalf - (long) syntheticPartitionA,
                Integer.MAX_VALUE);
        if (findMedian(new int[]{1, 3}, new int[]{2}) != 2.0
                || findMedian(new int[]{1, 2}, new int[]{3, 4}) != 2.5
                || findMedian(new int[]{}, new int[]{1}) != 1.0
                || !Double.isNaN(findMedian(new int[]{}, new int[]{}))
                || findMedian(new int[]{-5, -2, 4},
                        new int[]{-3, -1, 8}) != -1.5
                || findMedian(new int[]{Integer.MAX_VALUE},
                        new int[]{Integer.MAX_VALUE}) != 2147483647.0
                || !Double.isNaN(findMedian(null, new int[]{1}))
                || syntheticTotal != 4294967294L
                || syntheticPartitionA < 0
                || syntheticPartitionA > Integer.MAX_VALUE
                || syntheticPartitionB < 0
                || syntheticPartitionB > Integer.MAX_VALUE
                || (long) syntheticPartitionA + (long) syntheticPartitionB
                        != syntheticHalf
                || clampPartition(Long.MAX_VALUE, Integer.MAX_VALUE)
                        != Integer.MAX_VALUE
                || clampPartition(Long.MIN_VALUE, Integer.MAX_VALUE) != 0) {
            throw new AssertionError("Median validation mismatch");
        }

        System.out.println("Odd median [1,3],[2]: "
                + findMedian(new int[]{1, 3}, new int[]{2}));
        System.out.println("Even median [1,2],[3,4]: "
                + findMedian(new int[]{1, 2}, new int[]{3, 4}));
        System.out.println("Empty, duplicate, negative, and large-value cases passed");
        System.out.println("Wide-length partition arithmetic checks passed");
    }
}
