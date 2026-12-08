package java8.withoutstream.advanced;

import java.util.PriorityQueue;

/*
 * Problem: Find the minimum refueling stops to reach a target.
 * Approach: Add crossed stations to a max heap, then refuel with the largest
 *           available amount whenever the current reached distance is insufficient.
 * Time: O(n log n).
 * Space: O(n).
 */
public class P210_MinimumRefuelingStops {
    public static int minimumRefuelingStops(int startFuel, int target,
                                            int[] positions, int[] fuels) {
        if (target < 0 || positions == null || fuels == null
                || positions.length != fuels.length) {
            return -1;
        }
        if (startFuel < 0) {
            return -1;
        }

        int previousPosition = 0;
        for (int index = 0; index < positions.length; index++) {
            if (positions[index] < previousPosition
                    || fuels[index] < 0
                    || positions[index] > target) {
                return -1;
            }
            previousPosition = positions[index];
        }

        if (target == 0) {
            return 0;
        }
        if ((long) startFuel >= (long) target) {
            return 0;
        }

        PriorityQueue<Integer> availableFuel =
                new PriorityQueue<Integer>(11,
                        (first, second) -> Integer.compare(second, first));
        long reached = (long) startFuel;
        int stops = 0;

        for (int index = 0; index < positions.length; index++) {
            while (!availableFuel.isEmpty() && reached < positions[index]) {
                reached += availableFuel.poll();
                stops++;
            }
            if (reached < positions[index]) {
                return -1;
            }
            availableFuel.offer(fuels[index]);
        }

        while (reached < target) {
            if (availableFuel.isEmpty()) {
                return -1;
            }
            reached += availableFuel.poll();
            stops++;
        }
        return stops;
    }

    public static void main(String[] args) {
        int[] positions = {10, 20, 30, 60};
        int[] fuels = {60, 30, 30, 40};
        if (minimumRefuelingStops(10, 100, positions, fuels) != 2
                || minimumRefuelingStops(10, 10, positions, fuels) != -1
                || minimumRefuelingStops(0, 1, new int[]{0}, new int[]{1}) != 1
                || minimumRefuelingStops(1, 2, new int[]{}, new int[]{}) != -1
                || minimumRefuelingStops(10, 100, null, fuels) != -1
                || minimumRefuelingStops(10, 100,
                        new int[]{20, 10}, new int[]{1, 1}) != -1
                || minimumRefuelingStops(10, 100,
                        new int[]{10}, new int[]{-1}) != -1
                || minimumRefuelingStops(10, 0,
                        new int[]{-1}, new int[]{5}) != -1
                || minimumRefuelingStops(10, 0,
                        new int[]{10, 5}, new int[]{1, 1}) != -1
                || minimumRefuelingStops(100, 100,
                        new int[]{20, 10}, new int[]{1, 1}) != -1
                || minimumRefuelingStops(100, 100,
                        new int[]{10}, new int[]{-1}) != -1
                || minimumRefuelingStops(10, 0,
                        new int[]{}, new int[]{}) != 0
                || minimumRefuelingStops(100, 50,
                        new int[]{}, new int[]{}) != 0) {
            throw new AssertionError("Refueling validation mismatch");
        }

        System.out.println("Minimum refueling stops: "
                + minimumRefuelingStops(10, 100, positions, fuels));
        System.out.println("Target, empty-route, unsorted, negative, and no-route cases passed");
    }
}
