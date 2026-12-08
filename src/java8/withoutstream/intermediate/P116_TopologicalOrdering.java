package java8.withoutstream.intermediate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;

/*
 * Problem: Return a deterministic topological order or indicate a cycle.
 * Approach: Build indegrees and repeatedly remove the smallest available vertex with Kahn's algorithm.
 * Time: Expected O(e + n log n), using hash-based duplicate detection.
 * Space: O(n + e) for the graph.
 */
public class P116_TopologicalOrdering {
    public static Optional<List<Integer>> topologicalOrder(int n, int[][] edges) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be non-negative");
        }
        if (edges == null) {
            throw new IllegalArgumentException("Edges must not be null");
        }

        List<Set<Integer>> graph = new ArrayList<Set<Integer>>();
        int[] indegree = new int[n];
        for (int i = 0; i < n; i++) {
            graph.add(new HashSet<Integer>());
        }

        for (int[] edge : edges) {
            if (edge == null || edge.length != 2) {
                throw new IllegalArgumentException("Each edge must contain two vertices");
            }
            int from = edge[0];
            int to = edge[1];
            if (from < 0 || from >= n || to < 0 || to >= n) {
                throw new IllegalArgumentException("Edge vertex outside 0 through n-1");
            }
            if (graph.get(from).add(Integer.valueOf(to))) {
                indegree[to]++;
            }
        }

        PriorityQueue<Integer> available = new PriorityQueue<Integer>();
        for (int vertex = 0; vertex < n; vertex++) {
            if (indegree[vertex] == 0) {
                available.offer(Integer.valueOf(vertex));
            }
        }

        List<Integer> order = new ArrayList<Integer>();
        while (!available.isEmpty()) {
            int vertex = available.poll().intValue();
            order.add(Integer.valueOf(vertex));
            for (Integer next : graph.get(vertex)) {
                int neighbor = next.intValue();
                indegree[neighbor]--;
                if (indegree[neighbor] == 0) {
                    available.offer(Integer.valueOf(neighbor));
                }
            }
        }
        return order.size() == n
                ? Optional.of(order)
                : Optional.<List<Integer>>empty();
    }

    public static void main(String[] args) {
        Optional<List<Integer>> sample =
                topologicalOrder(4, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}});
        if (!sample.isPresent() || !sample.get().equals(
                java.util.Arrays.asList(Integer.valueOf(0), Integer.valueOf(1),
                        Integer.valueOf(2), Integer.valueOf(3)))) {
            throw new AssertionError("Sample topological order mismatch");
        }
        Optional<List<Integer>> duplicate = topologicalOrder(
                3, new int[][]{{0, 1}, {0, 1}, {1, 2}});
        if (!duplicate.isPresent()) {
            throw new AssertionError("Duplicate edges should not create a cycle");
        }
        if (topologicalOrder(2, new int[][]{{0, 1}, {1, 0}}).isPresent()
                || topologicalOrder(1, new int[][]{{0, 0}}).isPresent()) {
            throw new AssertionError("Cycle should produce empty Optional");
        }
        Optional<List<Integer>> disconnected =
                topologicalOrder(4, new int[][]{{2, 3}});
        if (!disconnected.isPresent()
                || !disconnected.get().equals(java.util.Arrays.asList(
                        Integer.valueOf(0), Integer.valueOf(1),
                        Integer.valueOf(2), Integer.valueOf(3)))) {
            throw new AssertionError("Disconnected or deterministic ordering mismatch");
        }
        Optional<List<Integer>> empty =
                topologicalOrder(0, new int[0][0]);
        if (!empty.isPresent() || !empty.get().isEmpty()) {
            throw new AssertionError("Zero-vertex order should be present and empty");
        }
        try {
            topologicalOrder(2, null);
            throw new AssertionError("Null edges should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
        try {
            topologicalOrder(2, new int[][]{{0, 2}});
            throw new AssertionError("Invalid vertex should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }

        System.out.println("Sample order: " + sample.get());
        System.out.println("Zero, disconnected, duplicate, invalid, and cycle cases passed");
    }
}
