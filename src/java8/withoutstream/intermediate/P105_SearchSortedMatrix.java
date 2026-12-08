package java8.withoutstream.intermediate;

/*
 * Problem: Search a row- and column-sorted matrix.
 * Approach: Staircase search from the top-right for regular matrices; bounded row search for ragged matrices.
 * Time: O(m+n) for rectangular matrices, O(m log n) for ragged matrices.
 * Space: O(1).
 */
public class P105_SearchSortedMatrix {
    public static boolean search(int[][] matrix, int target) {
        if (matrix == null || matrix.length == 0) {
            return false;
        }

        int referenceWidth = -1;
        boolean ragged = false;
        for (int row = 0; row < matrix.length; row++) {
            if (matrix[row] == null) {
                ragged = true;
                continue;
            }
            if (referenceWidth == -1) {
                referenceWidth = matrix[row].length;
            } else if (referenceWidth != matrix[row].length) {
                ragged = true;
            }
        }
        if (referenceWidth == -1) {
            return false;
        }

        if (ragged) {
            for (int row = 0; row < matrix.length; row++) {
                if (matrix[row] == null) {
                    continue;
                }
                if (binarySearchRow(matrix[row], target)) {
                    return true;
                }
            }
            return false;
        }

        if (referenceWidth == 0) {
            return false;
        }
        int row = 0;
        int column = referenceWidth - 1;
        while (row < matrix.length && column >= 0) {
            int value = matrix[row][column];
            if (value == target) {
                return true;
            }
            if (value > target) {
                column--;
            } else {
                row++;
            }
        }
        return false;
    }

    private static boolean binarySearchRow(int[] row, int target) {
        int low = 0;
        int high = row.length - 1;
        while (low <= high) {
            int middle = low + ((high - low) >>> 1);
            if (row[middle] == target) {
                return true;
            }
            if (row[middle] < target) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }
        return false;
    }

    private static void verify(int[][] matrix, int target, boolean expected) {
        boolean actual = search(matrix, target);
        if (actual != expected) {
            throw new AssertionError("Target " + target + " expected " + expected
                    + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify(new int[][] {{1, 4, 7}, {3, 6, 9}, {5, 8, 11}}, 8, true);
        verify(new int[][] {{1, 4, 7}, {3, 6, 9}, {5, 8, 11}}, 10, false);
        verify(null, 1, false);
        verify(new int[][] {}, 1, false);
        verify(new int[][] {{}, {}}, 1, false);
        verify(new int[][] {null, null}, 1, false);
        verify(new int[][] {{-5, -2}, {-1, 3}}, -1, true);
        verify(new int[][] {{1, 1}, {1, 1}}, 1, true);
        verify(new int[][] {{1, 4, 7}, null, {5, 8, 11}}, 8, true);
        verify(new int[][] {{1, 2}, {3}, {4, 5, 6}}, 6, true);
        verify(new int[][] {{1, 2}, {3}, {4, 5, 6}}, 7, false);

        System.out.println("Matrix target 8 found: "
                + search(new int[][] {{1, 4, 7}, {3, 6, 9}, {5, 8, 11}}, 8));
        System.out.println("Null, empty, ragged, null rows, negative, duplicate, out-of-range, and boundary cases passed");
    }
}
