package java8.withoutstream.advanced;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/*
 * Problem: Find k points nearest to the origin with deterministic ties.
 * Approach: Use an exact BigInteger max-heap so overflow cannot alter distance
 *           order; comparator uses distance, then x, then y.
 * Time: O(n log k).
 * Space: O(k).
 */
public class P203_KNearestPoints {
    public static class Point {
        public final int x;
        public final int y;

        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return "(" + x + "," + y + ")";
        }
    }

    private static BigInteger squaredDistance(Point point) {
        BigInteger bx = BigInteger.valueOf((long) point.x);
        BigInteger by = BigInteger.valueOf((long) point.y);
        return bx.multiply(bx).add(by.multiply(by));
    }

    public static List<Point> kNearest(List<Point> points, int k) {
        if (points == null || k <= 0) {
            return Collections.emptyList();
        }
        if (k > points.size()) {
            k = points.size();
        }

        PriorityQueue<Point> heap =
                new PriorityQueue<Point>(k > 0 ? k : 1,
                        new Comparator<Point>() {
                            public int compare(Point left, Point right) {
                                int distance =
                                        squaredDistance(right).compareTo(
                                                squaredDistance(left));
                                if (distance != 0) {
                                    return distance;
                                }
                                if (left.x != right.x) {
                                    return Integer.compare(right.x, left.x);
                                }
                                return Integer.compare(right.y, left.y);
                            }
                        });

        for (Point point : points) {
            if (point == null) {
                continue;
            }
            if (heap.size() < k) {
                heap.offer(point);
            } else if (heap.size() > 0
                    && compareCandidate(point, heap.peek()) < 0) {
                heap.poll();
                heap.offer(point);
            }
        }

        List<Point> result = new ArrayList<Point>(heap);
        Collections.sort(result, new Comparator<Point>() {
            public int compare(Point left, Point right) {
                int distance = squaredDistance(left).compareTo(
                        squaredDistance(right));
                if (distance != 0) {
                    return distance;
                }
                if (left.x != right.x) {
                    return Integer.compare(left.x, right.x);
                }
                return Integer.compare(left.y, right.y);
            }
        });
        return result;
    }

    private static int compareCandidate(Point left, Point right) {
        int distance = squaredDistance(left).compareTo(squaredDistance(right));
        if (distance != 0) {
            return distance;
        }
        if (left.x != right.x) {
            return Integer.compare(left.x, right.x);
        }
        return Integer.compare(left.y, right.y);
    }

    public static void main(String[] args) {
        List<Point> points = new ArrayList<Point>();
        points.add(new Point(1, 1));
        points.add(new Point(2, 2));
        points.add(new Point(3, 3));
        points.add(new Point(-1, -1));
        List<Point> nearest = kNearest(points, 2);
        if (nearest.size() != 2
                || nearest.get(0).x != -1
                || nearest.get(1).x != 1
                || !kNearest(null, 2).isEmpty()
                || kNearest(points, 0).size() != 0) {
            throw new AssertionError("K-nearest validation mismatch");
        }

        List<Point> overflow = new ArrayList<Point>();
        overflow.add(new Point(Integer.MAX_VALUE, Integer.MAX_VALUE));
        overflow.add(new Point(Integer.MIN_VALUE, 0));
        overflow.add(new Point(1, 0));
        List<Point> nearestOverflow = kNearest(overflow, 2);
        if (nearestOverflow.size() != 2
                || nearestOverflow.get(0).x != 1
                || nearestOverflow.get(1).x != Integer.MIN_VALUE) {
            throw new AssertionError("Overflow-safe ordering mismatch");
        }

        System.out.println("Nearest two: " + nearest);
        System.out.println("Large-coordinate, null, k <= 0, and deterministic-tie cases passed");
    }
}
