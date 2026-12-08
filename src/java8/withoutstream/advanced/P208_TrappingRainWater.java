package java8.withoutstream.advanced;

/*
 * Problem: Calculate trapped rain water in a 1D elevation map.
 * Approach: Move two pointers inward while retaining the maximum height
 *           seen on each side; the shorter side determines current water.
 * Time: O(n).
 * Space: O(1).
 */
public class P208_TrappingRainWater {
    public static long trappedWater(int[] elevations) {
        if (elevations == null) {
            return -1L;
        }
        if (elevations.length < 3) {
            for (int elevation : elevations) {
                if (elevation < 0) {
                    return -1L;
                }
            }
            return 0L;
        }

        int left = 0;
        int right = elevations.length - 1;
        int leftMaximum = elevations[left];
        int rightMaximum = elevations[right];
        if (leftMaximum < 0 || rightMaximum < 0) {
            return -1L;
        }
        long water = 0L;

        while (left < right) {
            if (leftMaximum <= rightMaximum) {
                left++;
                if (left >= elevations.length) {
                    break;
                }
                if (elevations[left] < 0) {
                    return -1L;
                }
                if (elevations[left] >= leftMaximum) {
                    leftMaximum = elevations[left];
                } else {
                    water += (long) leftMaximum - elevations[left];
                }
            } else {
                right--;
                if (elevations[right] < 0) {
                    return -1L;
                }
                if (elevations[right] >= rightMaximum) {
                    rightMaximum = elevations[right];
                } else {
                    water += (long) rightMaximum - elevations[right];
                }
            }
        }
        return water;
    }

    public static void main(String[] args) {
        int[] sample = {0,1,0,2,1,0,1,3,2,1,2,1};
        if (trappedWater(sample) != 6L
                || trappedWater(null) != -1L
                || trappedWater(new int[]{}) != 0L
                || trappedWater(new int[]{5, 4}) != 0L
                || trappedWater(new int[]{-1, 0, -1}) != -1L
                || trappedWater(new int[]{3, 0, 1, 3, 0, 2}) != 7L
                || trappedWater(new int[]{5, 5, 5}) != 0L) {
            throw new AssertionError("Rain-water validation mismatch");
        }

        System.out.println("Trapped water: " + trappedWater(sample));
        System.out.println("Null, short, negative, duplicate-maximum, and edge cases passed");
    }
}
