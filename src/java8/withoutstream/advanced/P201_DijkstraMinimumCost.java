package java8.withoutstream.advanced;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/*
 * Problem: Find minimum cost from a start vertex to a destination in a weighted graph.
 * Approach: Dijkstra relaxation with exact BigInteger distances; throw if the
 *           reachable shortest cost does not fit in the public long result.
 * Time: O(V + E log(E + 1)) graph/queue operations, plus BigInteger arithmetic.
 * Space: O(V + E).
 */
public class P201_DijkstraMinimumCost {
    public static class Edge {
        private final String destination;
        private final long cost;

        public Edge(String destination, long cost) {
            this.destination = destination;
            this.cost = cost;
        }
    }

    private static class QueueEntry implements Comparable<QueueEntry> {
        private final String vertex;
        private final BigInteger distance;

        private QueueEntry(String vertex, BigInteger distance) {
            this.vertex = vertex;
            this.distance = distance;
        }

        @Override
        public int compareTo(QueueEntry other) {
            return distance.compareTo(other.distance);
        }
    }

    public static long minimumCost(Map<String, List<Edge>> graph,
                                   String start, String destination) {
        if (graph == null || graph.isEmpty()) {
            return -1L;
        }
        if (containsNegativeEdge(graph)) {
            return -1L;
        }
        if (start == null || destination == null || !graph.containsKey(start)) {
            return -1L;
        }
        if (start.equals(destination)) {
            return 0L;
        }

        Map<String, BigInteger> distances =
                new HashMap<String, BigInteger>();
        PriorityQueue<QueueEntry> queue =
                new PriorityQueue<QueueEntry>();

        distances.put(start, BigInteger.ZERO);
        queue.offer(new QueueEntry(start, BigInteger.ZERO));
        while (!queue.isEmpty()) {
            QueueEntry entry = queue.poll();
            BigInteger recorded = distances.get(entry.vertex);
            if (recorded == null || !entry.distance.equals(recorded)) {
                continue;
            }
            if (entry.vertex.equals(destination)) {
                // The queue is ordered by exact distance, so this is the true
                // shortest route; overflow cannot hide a representable route.
                return entry.distance.longValueExact();
            }

            List<Edge> edges = graph.get(entry.vertex);
            if (edges == null) {
                continue;
            }
            for (Edge edge : edges) {
                if (edge == null || edge.destination == null) {
                    continue;
                }
                if (!graph.containsKey(edge.destination)
                        && !edge.destination.equals(destination)) {
                    continue;
                }
                BigInteger candidate = entry.distance.add(
                        BigInteger.valueOf(edge.cost));
                BigInteger known = distances.get(edge.destination);
                if (known == null || candidate.compareTo(known) < 0) {
                    distances.put(edge.destination, candidate);
                    queue.offer(new QueueEntry(edge.destination, candidate));
                }
            }
        }
        return -1L;
    }

    private static boolean containsNegativeEdge(Map<String, List<Edge>> graph) {
        for (List<Edge> edges : graph.values()) {
            if (edges == null) {
                continue;
            }
            for (Edge edge : edges) {
                if (edge != null && edge.cost < 0L) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void addEdge(Map<String, List<Edge>> graph,
                                String source, String destination, long cost) {
        List<Edge> edges = graph.get(source);
        if (edges == null) {
            edges = new ArrayList<Edge>();
            graph.put(source, edges);
        }
        edges.add(new Edge(destination, cost));
    }

    public static void main(String[] args) {
        Map<String, List<Edge>> sample = new HashMap<String, List<Edge>>();
        sample.put("A", new ArrayList<Edge>());
        sample.put("B", new ArrayList<Edge>());
        sample.put("C", new ArrayList<Edge>());
        sample.put("D", new ArrayList<Edge>());
        addEdge(sample, "A", "B", 2L);
        addEdge(sample, "A", "C", 5L);
        addEdge(sample, "B", "C", 1L);
        addEdge(sample, "C", "D", 3L);
        if (minimumCost(sample, "A", "D") != 6L) {
            throw new AssertionError("Sample shortest cost mismatch");
        }
        if (minimumCost(sample, "A", "A") != 0L
                || minimumCost(sample, "A", "X") != -1L
                || minimumCost(null, "A", "D") != -1L) {
            throw new AssertionError("Start/destination/null/unreachable mismatch");
        }

        Map<String, List<Edge>> negative = new HashMap<String, List<Edge>>();
        negative.put("A", new ArrayList<Edge>());
        negative.put("B", new ArrayList<Edge>());
        addEdge(negative, "A", "B", -1L);
        if (minimumCost(negative, "A", "B") != -1L) {
            throw new AssertionError("Negative-edge rejection mismatch");
        }
        Map<String, List<Edge>> disconnectedNegative =
                new HashMap<String, List<Edge>>();
        disconnectedNegative.put("A", new ArrayList<Edge>());
        disconnectedNegative.put("B", new ArrayList<Edge>());
        disconnectedNegative.put("X", new ArrayList<Edge>());
        addEdge(disconnectedNegative, "A", "B", 2L);
        addEdge(disconnectedNegative, "X", "X", -1L);
        if (minimumCost(disconnectedNegative, "A", "B") != -1L
                || minimumCost(disconnectedNegative, "A", "A") != -1L) {
            throw new AssertionError("Disconnected negative-edge prevalidation mismatch");
        }

        Map<String, List<Edge>> duplicate = new HashMap<String, List<Edge>>();
        duplicate.put("A", new ArrayList<Edge>());
        duplicate.put("B", new ArrayList<Edge>());
        addEdge(duplicate, "A", "B", 9L);
        addEdge(duplicate, "A", "B", 9L);
        addEdge(duplicate, "A", "B", 4L);
        if (minimumCost(duplicate, "A", "B") != 4L) {
            throw new AssertionError("Duplicate-edge mismatch");
        }

        Map<String, List<Edge>> overflowing = new HashMap<String, List<Edge>>();
        overflowing.put("A", new ArrayList<Edge>());
        overflowing.put("B", new ArrayList<Edge>());
        overflowing.put("D", new ArrayList<Edge>());
        addEdge(overflowing, "A", "B", Long.MAX_VALUE);
        addEdge(overflowing, "B", "D", 1L);
        boolean overflowThrown = false;
        try {
            minimumCost(overflowing, "A", "D");
        } catch (ArithmeticException expected) {
            overflowThrown = true;
        }
        if (!overflowThrown) {
            throw new AssertionError("Unrepresentable shortest path must throw");
        }

        addEdge(overflowing, "A", "D", 7L);
        addEdge(overflowing, "A", "C", 2L);
        overflowing.put("C", new ArrayList<Edge>());
        addEdge(overflowing, "C", "D", 3L);
        if (minimumCost(overflowing, "A", "D") != 5L) {
            throw new AssertionError(
                    "Representable alternate route was obscured by overflow");
        }

        System.out.println("A to D minimum cost: " + minimumCost(sample, "A", "D"));
        System.out.println("Start=destination, unreachable, null graph, negative edges anywhere, and duplicates passed");
        System.out.println("Unrepresentable shortest path throws; representable alternate path passed");
    }
}
