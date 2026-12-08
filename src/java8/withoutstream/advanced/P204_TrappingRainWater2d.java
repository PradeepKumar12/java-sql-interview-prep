package java8.withoutstream.advanced;

import java.util.PriorityQueue;

/*
 * Problem: Calculate rain water trapped in a rectangular non-negative height grid.
 * Approach: Seed boundary cells in a minimum-heap and relax effective boundary
 *           heights through a visited flood fill.
 * Time: O(rc log(rc)).
 * Space: O(rc).
 */
public class P204_TrappingRainWater2d {
    private static class Cell implements Comparable<Cell> {
        final int row;
        final int column;
        final int effectiveHeight;

        Cell(int row, int column, int effectiveHeight) {
            this.row = row;
            this.column = column;
            this.effectiveHeight = effectiveHeight;
        }

        public int compareTo(Cell other) {
            int height = Integer.compare(effectiveHeight,
                    other.effectiveHeight);
            if (height != 0) {
                return height;
            }
            int rowComparison = Integer.compare(row, other.row);
            if (rowComparison != 0) {
                return rowComparison;
            }
            return Integer.compare(column, other.column);
        }
    }

    public static long trapRainWater(int[][] grid) {
        if (grid == null || grid.length == 0
                || grid[0] == null || grid[0].length == 0) {
            return -1L;
        }

        int rows = grid.length;
        int columns = grid[0].length;
        for (int r = 0; r < rows; r++) {
            if (grid[r] == null || grid[r].length != columns) {
                return -1L;
            }
            for (int c = 0; c < columns; c++) {
                if (grid[r][c] < 0) {
                    return -1L;
                }
            }
        }
        if (rows < 3 || columns < 3) {
            return 0L;
        }

        boolean[][] visited = new boolean[rows][columns];
        PriorityQueue<Cell> heap = new PriorityQueue<Cell>();
        for (int r = 0; r < rows; r++) {
            offerBoundary(heap, visited, grid, r, 0);
            offerBoundary(heap, visited, grid, r, columns - 1);
        }
        for (int c = 1; c < columns - 1; c++) {
            offerBoundary(heap, visited, grid, 0, c);
            offerBoundary(heap, visited, grid, rows - 1, c);
        }

        long trapped = 0L;
        int[] rowDelta = {-1, 1, 0, 0};
        int[] columnDelta = {0, 0, -1, 1};
        while (!heap.isEmpty()) {
            Cell cell = heap.poll();
            for (int direction = 0; direction < 4; direction++) {
                int nextRow = cell.row + rowDelta[direction];
                int nextColumn = cell.column + columnDelta[direction];
                if (nextRow < 0 || nextRow >= rows
                        || nextColumn < 0 || nextColumn >= columns
                        || visited[nextRow][nextColumn]) {
                    continue;
                }
                visited[nextRow][nextColumn] = true;
                int neighborHeight = grid[nextRow][nextColumn];
                if (neighborHeight < cell.effectiveHeight) {
                    long water = (long) cell.effectiveHeight
                            - (long) neighborHeight;
                    if (trapped > Long.MAX_VALUE - water) {
                        throw new ArithmeticException(
                                "Trapped-water result exceeds long");
                    }
                    trapped += water;
                }
                int nextEffective = Math.max(cell.effectiveHeight,
                        neighborHeight);
                heap.offer(new Cell(nextRow, nextColumn, nextEffective));
            }
        }
        return trapped;
    }

    private static void offerBoundary(PriorityQueue<Cell> heap,
                                      boolean[][] visited, int[][] grid,
                                      int row, int column) {
        if (!visited[row][column]) {
            visited[row][column] = true;
            heap.offer(new Cell(row, column, grid[row][column]));
        }
    }

    public static void main(String[] args) {
        int[][] sample = {
                {1, 4, 3, 1, 3, 2},
                {3, 2, 1, 3, 2, 4},
                {2, 3, 3, 2, 3, 1}
        };
        if (trapRainWater(sample) != 4L
                || trapRainWater(null) != -1L
                || trapRainWater(new int[0][0]) != -1L
                || trapRainWater(new int[][]{{1, 2}, {3}}) != -1L
                || trapRainWater(new int[][]{{1, -1}, {1, 1}}) != -1L
                || trapRainWater(new int[][]{{1, 1, 1}, {1, 1, 1}}) != 0L) {
            throw new AssertionError("2D rain-water validation mismatch");
        }

        System.out.println("Sample trapped water: " + trapRainWater(sample));
        System.out.println("Null, ragged, negative, no-interior, and flat-grid cases passed");
    }
}
