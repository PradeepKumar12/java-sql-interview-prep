package java8.withoutstream.intermediate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/*
 * Problem: Schedule unit-time jobs before deadlines to maximize profit.
 * Approach: Sort jobs by profit descending and place each at the latest free slot.
 * Time: O(n log n + n alpha(n)) with union by rank and path compression.
 * Space: O(n).
 */
public class P113_JobsWithDeadlines {
    private static class Job {
        private final int profit;
        private final int deadline;

        private Job(int profit, int deadline) {
            this.profit = profit;
            this.deadline = deadline;
        }
    }

    private static class DisjointSet {
        private final int[] parent;
        private final byte[] rank;
        private final int[] predecessor;

        private DisjointSet(int size) {
            parent = new int[size];
            rank = new byte[size];
            predecessor = new int[size];
            for (int i = 0; i < size; i++) {
                parent[i] = i;
                predecessor[i] = i;
            }
        }

        private int find(int value) {
            int root = value;
            while (parent[root] != root) {
                root = parent[root];
            }
            // Compress iteratively so even a long predecessor chain is stack-safe.
            while (parent[value] != value) {
                int next = parent[value];
                parent[value] = root;
                value = next;
            }
            return predecessor[root];
        }

        private void union(int a, int b) {
            int rootA = root(a);
            int rootB = root(b);
            if (rootA == rootB) {
                return;
            }

            int minimumPredecessor = Math.min(predecessor[rootA],
                    predecessor[rootB]);
            if (rank[rootA] < rank[rootB]) {
                parent[rootA] = rootB;
                predecessor[rootB] = minimumPredecessor;
            } else if (rank[rootA] > rank[rootB]) {
                parent[rootB] = rootA;
                predecessor[rootA] = minimumPredecessor;
            } else {
                parent[rootB] = rootA;
                predecessor[rootA] = minimumPredecessor;
                rank[rootA]++;
            }
        }

        private int root(int value) {
            int root = value;
            while (parent[root] != root) {
                root = parent[root];
            }
            while (parent[value] != value) {
                int next = parent[value];
                parent[value] = root;
                value = next;
            }
            return root;
        }
    }

    public static long maximumProfit(Job[] jobs) {
        if (jobs == null) {
            return 0L;
        }

        List<Job> usable = new ArrayList<Job>();
        int capacity = 0;
        for (Job job : jobs) {
            if (job != null && job.profit > 0 && job.deadline > 0) {
                usable.add(job);
                if (job.deadline > capacity) {
                    capacity = job.deadline;
                }
            }
        }
        if (usable.isEmpty()) {
            return 0L;
        }
        // Only n positive-deadline jobs can ever be scheduled.
        capacity = Math.min(capacity, usable.size());

        Collections.sort(usable, new Comparator<Job>() {
            @Override
            public int compare(Job first, Job second) {
                int profitComparison = Integer.compare(second.profit, first.profit);
                if (profitComparison != 0) {
                    return profitComparison;
                }
                return Integer.compare(second.deadline, first.deadline);
            }
        });

        DisjointSet slots = new DisjointSet(capacity + 1);
        long profit = 0L;
        for (Job job : usable) {
            int deadline = Math.min(job.deadline, capacity);
            int available = slots.find(deadline);
            if (available > 0) {
                profit += job.profit;
                slots.union(available, slots.find(available - 1));
            }
        }
        return profit;
    }

    public static void main(String[] args) {
        Job[] sample = {
                new Job(100, 2),
                new Job(19, 1),
                new Job(27, 2),
                new Job(25, 1),
                new Job(15, 3)
        };
        long sampleProfit = maximumProfit(sample);
        if (sampleProfit != 142L) {
            throw new AssertionError("Sample profit mismatch: " + sampleProfit);
        }

        Job[] duplicates = {
                new Job(50, 1), new Job(50, 1),
                new Job(40, 2), new Job(30, 100)
        };
        if (maximumProfit(duplicates) != 120L) {
            throw new AssertionError("Duplicate-profit or oversized-deadline mismatch");
        }
        if (maximumProfit(null) != 0L
                || maximumProfit(new Job[]{new Job(-1, 2),
                        new Job(10, 0), null}) != 0L) {
            throw new AssertionError("Null, negative-profit, or non-positive-deadline mismatch");
        }

        Job[] predecessorChain = new Job[50001];
        long expectedChainProfit = 0L;
        for (int i = 0; i < predecessorChain.length - 1; i++) {
            int profit = predecessorChain.length - i;
            predecessorChain[i] = new Job(profit,
                    predecessorChain.length - i);
            expectedChainProfit += profit;
        }
        predecessorChain[predecessorChain.length - 1] =
                new Job(1, predecessorChain.length);
        expectedChainProfit++;
        if (maximumProfit(predecessorChain) != expectedChainProfit) {
            throw new AssertionError("50,001-job predecessor-chain mismatch");
        }

        System.out.println("Sample maximum profit: " + sampleProfit);
        System.out.println("Duplicate profits, oversized deadlines, null jobs, negatives, and no-capacity cases passed");
        System.out.println("50,001-job predecessor chain passed");
    }
}
