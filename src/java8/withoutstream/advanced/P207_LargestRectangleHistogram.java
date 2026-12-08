package java8.withoutstream.advanced;

/*
 * Problem: Find the largest rectangular area in a histogram.
 * Approach: Use a monotonic increasing stack of bar indices. Pop each taller
 *           bar when a lower bar arrives, and use the stack as its left boundary.
 * Time: O(n).
 * Space: O(n).
 */
public class P207_LargestRectangleHistogram {
    public static long largestRectangle(int[] heights) {
        if (heights == null) {
            return -1L;
        }

        int[] stack = new int[heights.length + 1];
        int top = -1;
        long largest = 0L;

        for (int index = 0; index <= heights.length; index++) {
            int currentHeight = index == heights.length ? 0 : heights[index];
            if (index < heights.length && heights[index] < 0) {
                return -1L;
            }

            while (top >= 0 && currentHeight < heights[stack[top]]) {
                int height = heights[stack[top]];
                top--;
                int left = top >= 0 ? stack[top] + 1 : 0;
                long area = (long) height * (long) (index - left);
                if (area > largest) {
                    largest = area;
                }
            }
            if (index < heights.length) {
                stack[++top] = index;
            }
        }
        return largest;
    }

    public static void main(String[] args) {
        if (largestRectangle(new int[]{2, 1, 5, 6, 2, 3}) != 10L
                || largestRectangle(new int[]{}) != 0L
                || largestRectangle(null) != -1L
                || largestRectangle(new int[]{-1, 2}) != -1L
                || largestRectangle(new int[]{0, 0, 0}) != 0L
                || largestRectangle(new int[]{7}) != 7L
                || largestRectangle(new int[]{4, 4, 4, 4}) != 16L) {
            throw new AssertionError("Histogram validation mismatch");
        }

        System.out.println("Largest rectangle [2,1,5,6,2,3]: "
                + largestRectangle(new int[]{2, 1, 5, 6, 2, 3}));
        System.out.println("Empty, zero, equal, negative, and one-bar cases passed");
    }
}
