package java8.withoutstream.basic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * Problem: Traverse each vertex reachable from a start vertex exactly once.
 * Approach: Use a FIFO queue and mark vertices visited when they are enqueued.
 * Time: O(V + E) for the graph.
 * Space: O(V) for the visited set, result, and queue.
 */
public class P015_GraphBreadthFirstSearch {

    public static List<String> breadthFirstSearch(Map<String, List<String>> adjacencyList, String start) {
        List<String> traversal = new ArrayList<String>();
        if (adjacencyList == null || start == null || !containsVertex(adjacencyList, start)) {
            return traversal;
        }

        Set<String> visited = new HashSet<String>();
        Deque<String> queue = new ArrayDeque<String>();
        visited.add(start);
        queue.addLast(start);

        while (!queue.isEmpty()) {
            String vertex = queue.removeFirst();
            traversal.add(vertex);
            List<String> neighbors = adjacencyList.get(vertex);
            if (neighbors == null) {
                continue;
            }
            for (String neighbor : neighbors) {
                if (neighbor != null && visited.add(neighbor)) {
                    queue.addLast(neighbor);
                }
            }
        }
        return traversal;
    }

    private static boolean containsVertex(Map<String, List<String>> adjacencyList, String target) {
        if (adjacencyList.containsKey(target)) {
            return true;
        }
        for (List<String> neighbors : adjacencyList.values()) {
            if (neighbors != null) {
                for (String neighbor : neighbors) {
                    if (target.equals(neighbor)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void verify(List<String> actual, String... expected) {
        if (actual.size() != expected.length) {
            throw new AssertionError("Expected " + expected.length + " vertices but got " + actual);
        }
        for (int i = 0; i < expected.length; i++) {
            if (!expected[i].equals(actual.get(i))) {
                throw new AssertionError("Expected traversal order differs: " + actual);
            }
        }
    }

    public static void main(String[] args) {
        Map<String, List<String>> graph = new java.util.LinkedHashMap<String, List<String>>();
        graph.put("A", java.util.Arrays.asList("B", "C"));
        graph.put("B", java.util.Arrays.asList("D"));
        graph.put("C", java.util.Arrays.asList("D"));
        graph.put("D", java.util.Arrays.asList("A"));
        graph.put("E", java.util.Collections.<String>emptyList());
        verify(breadthFirstSearch(graph, "A"), "A", "B", "C", "D");
        verify(breadthFirstSearch(graph, "E"), "E");
        verify(breadthFirstSearch(graph, "missing"));
        verify(breadthFirstSearch(null, "A"));
        verify(breadthFirstSearch(graph, null));

        System.out.println("BFS from A: " + breadthFirstSearch(graph, "A"));
        System.out.println("Edge cases: cycle, duplicate reachability, disconnected, missing/null start passed");
    }
}
