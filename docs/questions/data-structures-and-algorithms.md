# Data Structures and Algorithms Questions

Each listed sub-topic has Basic, Intermediate, and Advanced coverage. Coding questions are pending implementation; output-based snippets have not been run.

## Linked List

### P011 - Reverse a Singly Linked List
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P011_ReverseSinglyLinkedList.java`
Problem Statement: Implement an iterative method that reverses a singly linked list and returns the new head.
Sample Input and Expected Output: `1 -> 2 -> 3` -> `3 -> 2 -> 1`.
Edge Cases: Null head; one node; repeated values; ensure no cycle is introduced.
Expected Concepts: Node references, pointer updates, iteration.
Expected Time / Space Complexity: O(n) time and O(1) auxiliary space.
Follow-Up Questions: How would you reverse a sub-list between two positions? How does a doubly linked list change the operation?

### Q-DSA-LINKEDLIST-001 - Rewiring Node References
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What does this program print after reassigning the `next` references?
```java
public class LinkChanges {
    static class Node {
        int value;
        Node next;
        Node(int value) { this.value = value; }
    }

    public static void main(String[] args) {
        Node first = new Node(1);
        Node second = new Node(2);
        Node third = new Node(3);
        first.next = second;
        second.next = third;
        second.next = first;
        first.next = null;
        System.out.println(second.next.value);
        System.out.println(first.next == null);
    }
}
```
Output: not verified
Key Answer Points: `second.next` is changed to refer to `first`; setting `first.next` to null does not undo that reference. The list rooted at `first` and the references held by other nodes are distinct concerns.
Common Mistakes: Assuming nodes move automatically when one reference changes; overlooking unreachable nodes and cycles.
Follow-Up Questions: How can Floyd's algorithm detect a cycle? What references must be updated during iterative reversal?

### Q-DSA-LINKEDLIST-002 - Diagnosing a Linked-List Cycle
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A long-running list traversal occasionally never terminates after a concurrent update. How would you determine whether there is a cycle, and what design changes would prevent corrupted links?
Key Answer Points: Inspect link mutations and concurrency ownership; detect cycles with slow/fast pointers or a visited identity set for diagnosis; define synchronization or single-writer rules; distinguish intentional circular lists from corruption; test concurrent mutation and termination behavior.
Common Mistakes: Using value equality when node identity is required; assuming cycle detection alone fixes concurrent mutation; adding locking without identifying the ownership contract.
Follow-Up Questions: What are the time and space trade-offs of the two detection approaches? Why can a lock-free list require more than pointer reversal?

### P214 - Clone a Linked List with Random Pointers
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P214_CloneRandomPointerList.java`
Problem Statement: Deep-copy a singly linked list whose nodes each have `next` and `random` references. The `next` chain is acyclic; each `random` reference is either null or points to a node in that chain. Return the cloned head without retaining any reference to an original node.
Sample Input and Expected Output: Nodes `A -> B -> C` with random links `A -> C`, `B -> B`, `C -> null` -> an independent `A' -> B' -> C'` list with random links `A' -> C'`, `B' -> B'`, `C' -> null`.
Edge Cases: Null head; one node; null random pointers; self-random pointers; several nodes targeting the same node; values may repeat; verify all cloned links point only to cloned nodes.
Expected Concepts: Node identity, deep copying, identity-based mapping, two-pass reference reconstruction.
Expected Time / Space Complexity: O(n) time and O(n) auxiliary space.
Follow-Up Questions: How can the clone be built with O(1) auxiliary space by interleaving nodes? What constraints make interleaving unsafe?

## Stack

### P012 - Validate Balanced Brackets
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P012_BalancedBrackets.java`
Problem Statement: Determine whether a string containing `()`, `[]`, and `{}` has properly nested and matched brackets. Define how non-bracket characters are handled.
Sample Input and Expected Output: `"{[()]}"` -> `true`; `"([)]"` -> `false`.
Edge Cases: Empty string; unmatched opening or closing bracket; nested combinations; null input; non-bracket characters.
Expected Concepts: LIFO order, stack operations, validation.
Expected Time / Space Complexity: O(n) time and O(n) space.
Follow-Up Questions: How could you report the first error position? What changes if quotes and escaped characters must be ignored?

### Q-DSA-STACK-001 - Choosing a Stack Representation
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Compare `Stack`, `ArrayDeque`, and a custom linked-node stack for a single-threaded parser. Which would you choose and what constraints could change the choice?
Key Answer Points: `ArrayDeque` is generally preferred for stack use in modern Java; `Stack` is a legacy synchronized `Vector` subclass; a custom structure can expose specialized behavior but adds maintenance; account for null restrictions, memory, resizing, concurrency, and API needs.
Common Mistakes: Claiming `Stack` is always faster or always thread-safe enough; ignoring `ArrayDeque`'s null prohibition; implementing custom storage without a requirement.
Follow-Up Questions: Why does a deque support both stack and queue operations? What synchronization would a shared stack require?

### Q-DSA-STACK-002 - Stack Growth in Expression Evaluation
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A calculator accepts nested expressions, but deeply nested input causes memory pressure and malformed expressions sometimes leave stale state between requests. How would you redesign the evaluator?
Key Answer Points: Make parser state request-scoped; validate nesting and token sequences; use an explicit stack with bounded input/depth policy; define error recovery and cleanup; measure allocation under adversarial input; keep concurrent requests isolated.
Common Mistakes: Reusing a mutable static stack; only increasing limits; catching parse errors and returning a plausible numeric default.
Follow-Up Questions: When would a streaming parser be preferable? How can nesting limits be enforced without rejecting valid ordinary input?

## Queue

### P013 - Implement a Fixed-Capacity Circular Queue
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P013_CircularQueue.java`
Problem Statement: Implement a fixed-capacity integer queue supporting enqueue, dequeue, and empty/full checks in O(1) time.
Sample Input and Expected Output: Capacity 2; enqueue 4, enqueue 9, dequeue -> `4`, dequeue -> `9`.
Edge Cases: Zero or negative capacity; enqueue when full; dequeue when empty; wraparound; distinguish full from empty.
Expected Concepts: Head/tail indices, modular arithmetic, queue invariants.
Expected Time / Space Complexity: O(1) per operation and O(capacity) storage.
Follow-Up Questions: How could a size counter simplify full/empty detection? How would you make the queue dynamically resizable?

### Q-DSA-QUEUE-001 - FIFO Behavior with ArrayDeque
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What sequence is printed? Explain how `offer`, `poll`, and `peek` differ from methods that throw on failure.
```java
import java.util.ArrayDeque;
import java.util.Queue;

public class QueueOps {
    public static void main(String[] args) {
        Queue<Integer> queue = new ArrayDeque<Integer>();
        queue.offer(3);
        queue.offer(6);
        System.out.print(queue.poll() + " ");
        System.out.print(queue.peek() + " ");
        System.out.print(queue.poll());
    }
}
```
Output: not verified
Key Answer Points: Queue operations follow FIFO order. The `offer`/`poll`/`peek` forms report failure with a special value, whereas `add`/`remove`/`element` throw when they cannot perform the operation.
Common Mistakes: Treating `peek` as removal; assuming `ArrayDeque` accepts null elements.
Follow-Up Questions: How would a bounded queue signal backpressure? Which queue operations are atomic in a concurrent queue?

### Q-DSA-QUEUE-002 - Backpressure in a Producer-Consumer Pipeline
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: Producers can enqueue work faster than consumers process it, causing memory use to grow until the service becomes unstable. How would you choose and operate a queueing strategy?
Key Answer Points: Measure producer/consumer rates and queue age; use bounded capacity; define whether producers block, reject, shed, or persist work; size from latency and throughput objectives; expose saturation metrics; consider retries, ordering, and poison messages.
Common Mistakes: Using an unbounded queue as a reliability strategy; dropping work silently; increasing consumers without checking downstream capacity.
Follow-Up Questions: How would you implement graceful shutdown? What are the implications of retrying a task that may have partially completed?

### P215 - Implement a Bounded Blocking Queue
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P215_BoundedBlockingQueue.java`
Problem Statement: Implement a thread-safe FIFO queue of positive fixed capacity with `put` and `take` operations. `put` must block while full and `take` must block while empty; both must re-check their conditions after waking and propagate interruption without losing or duplicating an item. No shutdown operation is required.
Sample Input and Expected Output: Capacity `2`; put `A`, put `B`, take, put `C`, take, take -> `A`, `B`, `C` in that order.
Edge Cases: Non-positive capacity is rejected; null elements are rejected; a consumer waits on an empty queue; a producer waits on a full queue; interruption while waiting propagates `InterruptedException`; multiple producers and consumers must not lose or duplicate elements.
Expected Concepts: Mutual exclusion, condition variables, `while`-guarded waits, signaling, FIFO invariants, interruptible blocking.
Expected Time / Space Complexity: O(1) work per successful queue operation, excluding time spent waiting; O(capacity) storage.
Follow-Up Questions: How would you add close/shutdown semantics while allowing consumers to drain queued items? When is fair lock acquisition worth its throughput cost?

## Tree

### P014 - Find the Maximum Depth of a Binary Tree
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P014_BinaryTreeMaximumDepth.java`
Problem Statement: Return the number of nodes on the longest root-to-leaf path in a binary tree.
Sample Input and Expected Output: Root `1` with child `2`, and `2` with child `3` -> `3`.
Edge Cases: Empty tree; single node; left-skewed and right-skewed trees.
Expected Concepts: Recursion, tree traversal, base cases.
Expected Time / Space Complexity: O(n) time and O(h) call-stack space, where h is tree height.
Follow-Up Questions: How can an iterative level-order traversal calculate depth? What is the worst-case recursion depth?

### Q-DSA-TREE-001 - Binary Tree Versus Binary Search Tree
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: Explain the difference between a binary tree and a binary search tree. Which invariants enable ordered lookup, and what happens to lookup complexity when the tree becomes skewed?
Key Answer Points: A binary tree limits each node to at most two children but imposes no key-order rule. A BST maintains an ordering invariant; lookup is O(h), which can be O(log n) when balanced and O(n) when skewed.
Common Mistakes: Calling every binary tree a BST; assuming a BST is automatically balanced.
Follow-Up Questions: How do duplicate keys affect a BST contract? Which structures guarantee balancing?

### Q-DSA-TREE-002 - Tree Traversal Under Skewed Input
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A service builds a search tree from ordered incoming keys and later traverses it recursively. Latency and stack use degrade as the dataset grows. What design options would you evaluate?
Key Answer Points: Confirm insertion order and resulting height; use a self-balancing tree or a different index; consider iterative traversal; benchmark realistic and adversarial distributions; preserve ordering and update semantics; guard against untrusted inputs creating pathological structure.
Common Mistakes: Assuming tree depth is always logarithmic; replacing the structure without assessing range-query needs.
Follow-Up Questions: What operations make a balanced tree preferable to a hash table? How would you build a balanced tree from sorted input?

## Graph

### P015 - Breadth-First Search from a Start Vertex
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P015_GraphBreadthFirstSearch.java`
Problem Statement: Implement breadth-first traversal of a graph from a given start vertex using an adjacency-list representation. Return each reachable vertex once.
Sample Input and Expected Output: Edges `A-B`, `A-C`, `B-D`, start `A` -> traversal begins `A`, then its neighbors, then the next level.
Edge Cases: Empty graph; missing start vertex; disconnected vertices; cycles; deterministic neighbor ordering if output order is required.
Expected Concepts: Queue, visited set, adjacency list.
Expected Time / Space Complexity: O(V + E) time and O(V) additional space for the reachable component.
Follow-Up Questions: How would BFS find a shortest unweighted path? When is DFS a better fit?

### Q-DSA-GRAPH-001 - BFS Visit Order and Visited State
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What visit order does this program print? Why is a vertex marked visited when it is enqueued rather than when it is removed?
```java
import java.util.*;

public class BfsOrder {
    public static void main(String[] args) {
        Map<Integer, List<Integer>> graph = new LinkedHashMap<Integer, List<Integer>>();
        graph.put(1, Arrays.asList(2, 3));
        graph.put(2, Arrays.asList(1, 4));
        graph.put(3, Arrays.asList(1, 4));
        graph.put(4, Arrays.asList(2, 3));
        Queue<Integer> queue = new ArrayDeque<Integer>();
        Set<Integer> visited = new HashSet<Integer>();
        queue.add(1);
        visited.add(1);
        while (!queue.isEmpty()) {
            int node = queue.remove();
            System.out.print(node + " ");
            for (int next : graph.get(node)) {
                if (visited.add(next)) {
                    queue.add(next);
                }
            }
        }
    }
}
```
Output: not verified
Key Answer Points: BFS processes vertices in queue order and neighbors in adjacency-list order. Marking at enqueue prevents the same vertex being queued multiple times through different incoming edges.
Common Mistakes: Omitting the visited set on cyclic graphs; assuming a `HashMap` or `HashSet` provides a required traversal order.
Follow-Up Questions: How would you record parent links for path reconstruction? What changes for weighted edges?

### Q-DSA-GRAPH-002 - Keeping a Dependency Graph Consistent
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A build service stores task dependencies. New edges can introduce cycles, and workers sometimes process a task before one of its prerequisites. How would you enforce correctness as the graph changes?
Key Answer Points: Define edge direction and dependency semantics; validate acyclicity when adding edges or detect cycles during scheduling; use topological ordering; synchronize graph updates with scheduling snapshots; handle missing nodes and failures; test cycles and concurrent changes.
Common Mistakes: Confusing edge direction; treating BFS order as a topological order; validating once while permitting uncoordinated mutations.
Follow-Up Questions: How do DFS coloring and Kahn's algorithm detect cycles? How might incremental updates avoid recomputing the entire order?

### P116 - Topological Ordering with Cycle Detection
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P116_TopologicalOrdering.java`
Problem Statement: Given `n` vertices labeled `0` through `n-1` and directed prerequisite edges, return a valid topological order. Among currently available vertices, always choose the smallest label so the result is deterministic. Return an empty `Optional` if the graph contains a cycle. Duplicate edges have no effect.
Sample Input and Expected Output: `n = 4`, edges `[(0,1), (0,2), (1,3), (2,3)]` -> `[0, 1, 2, 3]`.
Edge Cases: Zero vertices returns an empty order; null inputs are rejected; invalid vertex labels are rejected; disconnected vertices are included; duplicate edges; self-loop or longer cycle returns empty.
Expected Concepts: Directed adjacency list, indegrees, Kahn's algorithm, min-priority queue, cycle detection.
Expected Time / Space Complexity: O((V + E) log V) time and O(V + E) space.
Follow-Up Questions: How would you enumerate all valid topological orders? How would you report a concrete cycle rather than only detecting one?

## Heap

### P016 - Find the kth Largest Value
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P016_KthLargestWithHeap.java`
Problem Statement: Return the kth-largest value from an integer array using a min-heap of at most k elements.
Sample Input and Expected Output: `[7, 2, 9, 4, 1]`, `k = 2` -> `7`.
Edge Cases: Null or empty input; k outside `1..n`; duplicates count as separate elements.
Expected Concepts: Priority queue, heap invariant, bounded auxiliary storage.
Expected Time / Space Complexity: O(n log k) time and O(k) space.
Follow-Up Questions: How would you return the kth-largest distinct value? When is quickselect preferable?

### Q-DSA-HEAP-001 - Heap Ordering in PriorityQueue
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What values are printed, and why does iterating over a `PriorityQueue` not necessarily print sorted order?
```java
import java.util.PriorityQueue;

public class HeapOrder {
    public static void main(String[] args) {
        PriorityQueue<Integer> queue = new PriorityQueue<Integer>();
        queue.add(8);
        queue.add(3);
        queue.add(5);
        System.out.println(queue.peek());
        while (!queue.isEmpty()) {
            System.out.print(queue.poll() + " ");
        }
    }
}
```
Output: not verified
Key Answer Points: A natural-order `PriorityQueue` exposes its smallest element at the head; repeated `poll` returns values in priority order. Its iterator is not specified to produce sorted order.
Common Mistakes: Assuming heap array layout is globally sorted; confusing min-heap and max-heap behavior.
Follow-Up Questions: How would you define a max-heap comparator safely? What are the costs of `offer`, `peek`, and `poll`?

### Q-DSA-HEAP-002 - Bounded Top-k on a Large Stream
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A telemetry pipeline must retain the largest k readings from a stream too large to store. How would you implement this with bounded memory, and what data-quality and concurrency issues must be addressed?
Key Answer Points: Keep a min-heap of at most k entries; replace the head only when a new value is larger; define tie and duplicate semantics; validate k and readings; synchronize or partition/merge heaps if concurrent; measure O(k) memory and O(log k) update cost.
Common Mistakes: Keeping all readings before sorting; using a comparator that overflows; ignoring whether equal readings represent separate records.
Follow-Up Questions: How can partial top-k results be merged? What changes if records expire over time?

## Hashing

### P017 - Count Word Frequencies
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P017_WordFrequency.java`
Problem Statement: Count occurrences of each word in an input list using a hash map. Define token normalization and null handling.
Sample Input and Expected Output: `["Java", "SQL", "Java"]` -> `Java: 2`, `SQL: 1` under case-sensitive matching.
Edge Cases: Empty list; repeated words; null list or elements; case and whitespace policy.
Expected Concepts: `Map`, hashing, `getOrDefault` or `merge`.
Expected Time / Space Complexity: O(n) expected time and O(u) space for u distinct words.
Follow-Up Questions: How would you return results in deterministic order? What affects hash-map worst-case behavior?

### Q-DSA-HASHING-001 - Updating a Frequency Map
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What count is printed after the three updates? What does `getOrDefault` do when the key is absent?
```java
import java.util.HashMap;
import java.util.Map;

public class Frequency {
    public static void main(String[] args) {
        Map<String, Integer> counts = new HashMap<String, Integer>();
        String[] words = {"tea", "coffee", "tea"};
        for (String word : words) {
            counts.put(word, counts.getOrDefault(word, 0) + 1);
        }
        System.out.println(counts.get("tea"));
    }
}
```
Output: not verified
Key Answer Points: The map stores a count per key; `getOrDefault` supplies the starting count without inserting a missing key by itself. `put` stores the incremented result.
Common Mistakes: Assuming `getOrDefault` mutates the map; using a mutable counter shared unsafely between threads.
Follow-Up Questions: How does `Map.merge` express this update? What properties must a custom key's `equals` and `hashCode` satisfy?

### Q-DSA-HASHING-002 - Idempotency Keys in a Distributed Service
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A payment endpoint uses an in-memory hash map to deduplicate requests, but duplicate charges still occur after restarts and across service instances. What architecture would address this?
Key Answer Points: Explain process-local map scope and lack of durability/coordination; persist idempotency keys with an atomic uniqueness constraint and request/result state; define retention, key scope, and retry semantics; make charge creation and deduplication transactionally consistent; monitor conflicts and failures.
Common Mistakes: Replacing `HashMap` with `ConcurrentHashMap` and assuming cross-instance durability; expiring keys before clients stop retrying; returning success before the durable result is committed.
Follow-Up Questions: How should a request with the same key but a different payload be handled? What failure windows remain between database commit and external payment processing?

## Greedy

### P018 - Select the Maximum Number of Non-Overlapping Intervals
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P018_IntervalScheduling.java`
Problem Statement: Given intervals with start and end times, select a maximum-size set of mutually non-overlapping intervals. State whether touching endpoints are allowed.
Sample Input and Expected Output: `[(1,3), (2,4), (3,5)]` -> two intervals if an end at time 3 may touch a start at time 3.
Edge Cases: Empty input; identical intervals; zero-length intervals; invalid start/end values; endpoint convention.
Expected Concepts: Greedy choice, sorting by finish time, compatibility.
Expected Time / Space Complexity: O(n log n) time and O(n) space if a sorted copy is made, or O(1) auxiliary space when sorting in place.
Follow-Up Questions: Why does choosing the earliest finishing compatible interval work? How does weighted interval scheduling differ?

### Q-DSA-GREEDY-001 - Proving a Greedy Choice
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: For unweighted interval scheduling, explain the exchange argument for choosing the compatible interval that finishes earliest. Why is "choose the shortest interval" not the same rule?
Key Answer Points: Any optimal solution's first interval can be exchanged for the earliest-finishing compatible interval without reducing the remaining feasible choices; shortest duration does not necessarily leave the most room after its finish time.
Common Mistakes: Claiming a locally attractive choice is optimal without a proof; mixing weighted and unweighted objectives.
Follow-Up Questions: What counterexample breaks the earliest-finish rule when intervals have weights? Which dynamic-programming state solves that variant?

### Q-DSA-GREEDY-002 - Greedy Scheduling with Business Priorities
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A scheduler chooses jobs by earliest deadline, but high-value jobs are frequently delayed and total value is poor. How would you determine whether a greedy strategy is appropriate and improve the model?
Key Answer Points: Clarify objective and constraints (count, value, deadlines, resources); construct counterexamples to current policy; prove a greedy-choice property before relying on a heuristic; consider weighted interval scheduling or optimization methods; measure fairness and starvation as well as total value.
Common Mistakes: Optimizing a proxy such as job count when business value is weighted; adding ad hoc tie-breakers without validating the objective.
Follow-Up Questions: When might a heuristic still be acceptable? How could fairness constraints be represented?

## Dynamic Programming

### P019 - Minimum Coins for an Amount
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P019_MinimumCoinChange.java`
Problem Statement: Given positive coin denominations and a non-negative amount, return the minimum number of coins required, or `-1` if it cannot be formed. Coins may be reused without limit.
Sample Input and Expected Output: Denominations `[1, 3, 4]`, amount `6` -> `2`.
Edge Cases: Amount zero; no denominations; invalid non-positive denomination; unreachable amount; duplicate denominations.
Expected Concepts: State definition, recurrence, bottom-up tabulation.
Expected Time / Space Complexity: O(amount × number of denominations) time and O(amount) space.
Follow-Up Questions: How would you reconstruct the selected coins? How does bounded coin supply change the recurrence?

### P117 - Reconstruct a Longest Increasing Subsequence
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P117_LongestIncreasingSubsequence.java`
Problem Statement: Return one longest strictly increasing subsequence of an integer array, preserving the original order. The returned values need not be unique when multiple longest subsequences exist, but must be a subsequence of the input.
Sample Input and Expected Output: `[10, 9, 2, 5, 3, 7, 101, 18]` -> one valid answer is `[2, 3, 7, 18]`.
Edge Cases: Null input is rejected; empty input returns an empty list; one element; duplicates do not extend a strictly increasing subsequence; all-decreasing input; multiple optimal answers.
Expected Concepts: Patience-sorting tails, binary search, predecessor indices, reconstruction.
Expected Time / Space Complexity: O(n log n) time and O(n) auxiliary space.
Follow-Up Questions: How would you count the number of longest subsequences? What changes for a non-decreasing subsequence?

### Q-DSA-DP-001 - Memoized Fibonacci Evaluation
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What value does this program print? Why does memoization reduce repeated work, and what remains a limitation?
```java
import java.util.HashMap;
import java.util.Map;

public class MemoFib {
    static int fib(int n, Map<Integer, Integer> cache) {
        if (n < 2) return n;
        if (cache.containsKey(n)) return cache.get(n);
        int value = fib(n - 1, cache) + fib(n - 2, cache);
        cache.put(n, value);
        return value;
    }

    public static void main(String[] args) {
        System.out.println(fib(6, new HashMap<Integer, Integer>()));
    }
}
```
Output: not verified
Key Answer Points: Cached subproblems are reused, giving linear numbers of subproblem evaluations; recursion depth remains O(n), and `int` overflows for sufficiently large Fibonacci values.
Common Mistakes: Assuming memoization removes recursion depth; overlooking numeric overflow; using one shared mutable cache without concurrency rules.
Follow-Up Questions: How would bottom-up iteration change memory and stack use? Which numeric type is suitable for larger results?

### Q-DSA-DP-002 - Memory Growth in a Dynamic Program
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A dynamic-programming solution is correct for small inputs but exceeds memory limits as input size grows. How would you identify whether state reduction is valid?
Key Answer Points: Write the state and dependency recurrence explicitly; identify which prior states are required; prove that discarded states are never revisited; roll arrays or compress dimensions only when dependency order supports it; preserve reconstruction needs; profile allocation and verify against a reference implementation.
Common Mistakes: Compressing state based only on observed outputs; overwriting a value before all dependent states use it; ignoring the need to reconstruct an actual solution.
Follow-Up Questions: How do iteration order and 0/1 versus unbounded knapsack differ? What tests can compare optimized and unoptimized versions?

## Big-O

### P020 - Find the First Duplicate with a Set
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P020_FirstDuplicate.java`
Problem Statement: Scan an integer array from left to right and return the first value whose second occurrence is encountered; return an explicit no-result value if none exists.
Sample Input and Expected Output: `[4, 7, 4, 7]` -> `4`.
Edge Cases: Empty input; null input; no duplicates; duplicate at the first possible position; negative values.
Expected Concepts: Hash set, traversal order, expected versus worst-case complexity.
Expected Time / Space Complexity: O(n) expected time and O(n) additional space.
Follow-Up Questions: How can memory be reduced when the value range is bounded? What is the worst-case lookup complexity of a hash set?

### Q-DSA-BIGO-001 - Nested Loop with a Doubling Counter
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What does this program print for n = 8, and what is its asymptotic time complexity as n grows? Explain the contribution of each loop.
```java
public class LoopCost {
    public static void main(String[] args) {
        int n = 8;
        int work = 0;
        for (int i = 1; i < n; i *= 2) {
            for (int j = 0; j < n; j++) {
                work++;
            }
        }
        System.out.println(work);
    }
}
```
Output: not verified
Key Answer Points: For n = 8, the outer loop takes the values 1, 2, and 4, so the printed count is 24. In general, the outer loop runs logarithmically many times and the inner loop runs n times per outer iteration, for O(n log n) time.
Common Mistakes: Multiplying by n twice; treating the doubling loop as linear; relying on the fixed literal value rather than analyzing general n.
Follow-Up Questions: What happens if the inner loop runs up to i rather than n? How should auxiliary space be analyzed separately?

### Q-DSA-BIGO-002 - Latency at Production Scale
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: An endpoint is fast on a small test dataset but times out after the dataset grows tenfold. The implementation uses nested searches and repeated list copying. How would you analyze and prioritize a fix?
Key Answer Points: Model input dimensions and identify dominant operations; distinguish asymptotic growth from allocation and constant factors; profile representative data; consider indexing or hashing where semantics permit; eliminate repeated copying; validate with scale tests and correctness checks; account for memory and update costs.
Common Mistakes: Quoting Big-O without checking actual hot paths; optimizing a micro-operation while retaining quadratic work; changing data structures without measuring their trade-offs.
Follow-Up Questions: How do amortized and worst-case complexity differ? How would you report complexity for multiple input dimensions?

## Intermediate Coding Additions

### P102 - LRU Cache
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P102_LRUCache.java`
Problem Statement: Implement a fixed-capacity least-recently-used cache with `get` and `put` operations. `get` returns a cached value or an explicit no-result value, and `put` inserts or updates a key and evicts the least recently used entry when capacity is exceeded.
Sample Input and Expected Output: Capacity `2`; put `(1,A)`, put `(2,B)`, get `1` -> `A`, put `(3,C)`, get `2` -> `-1`.
Edge Cases: Zero or negative capacity; null keys or values if the contract prohibits them; updating an existing key; capacity-one cache; tie-free eviction order.
Expected Concepts: Hash map, doubly linked list, access-order invariants, eviction.
Expected Time / Space Complexity: O(1) expected time for get and put and O(capacity) auxiliary space.
Key Answer Points: The map provides O(1) key lookup while the doubly linked list orders entries by recent use. Every successful get and every put of an existing key moves the entry to the most-recent end; inserting over capacity removes the least-recent head.
Common Mistakes: Only updating the map and not the node order; failing to detach a removed node before eviction; losing a linked reference during an update.
Follow-Up Questions: How would thread safety be added? How does complexity change for an LRU backed by `LinkedHashMap` with accessOrder enabled?

### P103 - Merge K Sorted Lists
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P103_MergeKSortedLists.java`
Problem Statement: Merge k sorted singly linked lists into one sorted singly linked list without copying values beyond what is needed for node reconstruction.
Sample Input and Expected Output: `1 -> 4 -> 5`, `1 -> 3 -> 4`, `2 -> 6` -> `1 -> 1 -> 2 -> 3 -> 4 -> 4 -> 5 -> 6`.
Edge Cases: Null list of lists; zero lists; null entries; empty lists; repeated values; one list.
Expected Concepts: Min-heap, linked-list nodes, stable tie handling, head/tail construction.
Expected Time / Space Complexity: O(n log k) time and O(k) auxiliary space, where n is the total number of nodes.
Key Answer Points: Insert each non-null list head, repeatedly remove the minimum node, append it to the result, and enqueue its successor. Null and empty lists must not be enqueued.
Common Mistakes: Comparing list objects instead of head values; losing the successor before advancing; allocating k log k repeated merges instead of one heap.
Follow-Up Questions: What changes for a divide-and-conquer merge? How could duplicate tie ordering be made deterministic?

### P104 - Merge Overlapping Intervals
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P104_MergeOverlappingIntervals.java`
Problem Statement: Merge inclusive integer intervals that overlap or touch and return the merged intervals in ascending start order.
Sample Input and Expected Output: `[[1,3],[2,6],[8,10],[15,18]]` -> `[[1,6],[8,10],[15,18]]`.
Edge Cases: Null input; empty input; intervals with reversed bounds; negative values; duplicate intervals; integer overflow when incrementing an end.
Expected Concepts: Sorting by start, greedy merging, validation.
Expected Time / Space Complexity: O(n log n) time and O(n) auxiliary space for returned intervals.
Key Answer Points: Sort a copy by start and, on ties, optionally by end. Merge when the next start is less than or equal to the current end for touching intervals. Use `long` or another overflow-safe rule if endpoints approach integer limits.
Common Mistakes: Mutating or sorting the caller's objects unintentionally; checking next.end instead of next.start; merging only strictly overlapping intervals when touching is requested.
Follow-Up Questions: How would the algorithm adapt to linked or streaming intervals? Which interval operations can be performed if no sorting is permitted?

## Advanced Coding Additions

### P202 - Edit Distance with Single-Array Optimization
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P202_EditDistance.java`
Problem Statement: Return the minimum edit distance between two strings using insert, delete, and replace operations, using at most O(min(m,n)) auxiliary space.
Sample Input and Expected Output: `"kitten"`, `"sitting"` -> `3`.
Edge Cases: Null strings; empty strings; identical strings; repeated characters; supplementary Unicode characters; Unicode surrogate pairs.
Expected Concepts: Dynamic programming, row dependence, in-place row updates, null and code-point semantics.
Expected Time / Space Complexity: O(mn) time and O(min(m,n)) auxiliary space.
Key Answer Points: Swap the dimensions if necessary so the rolling row is the shorter string. Keep the previous diagonal in a temporary variable while updating each row so insert, delete, and substitute values remain available. Apply a Unicode policy consistently before the character-by-character DP.
Common Mistakes: Overwriting the diagonal before it is used; spending O(mn) memory despite the optimization; comparing UTF-16 surrogate halves.
Follow-Up Questions: How would operation costs be generalized? How can backtracking recover operations with compressed memory?

### P203 - K Nearest Points in the Plane
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Files: `src/java8/withoutstream/advanced/P203_KNearestPoints.java`
Problem Statement: Given integer 2D points and k, return k points with the smallest squared Euclidean distance from the origin. Define a deterministic tie-breaker for equal distances.
Sample Input and Expected Output: `[(1,1),(2,2),(3,3),(-1,-1)]`, `k=2`, ties by x then y -> `(-1,-1),(1,1)`.
Edge Cases: Null input or null point; k <= 0 or greater than point count; duplicate coordinates; large coordinate magnitudes; overflow in squared distance.
Expected Concepts: Heap selection, comparator design, overflow-safe distance representation, tie-breaking.
Expected Time / Space Complexity: O(n log k) time and O(k) auxiliary space.
Key Answer Points: Maintain a max-heap of selected points ordered by distance and the explicit tie-breaker. For a candidate better than the heap root, replace the root. Use `long` or avoid overflow while preserving correct ordering.
Common Mistakes: Comparing integer overflow instead of squared distance; changing k as though it were an index; relying on a heap order that does not include the tie-breaker.
Follow-Up Questions: When can quickselect give lower average complexity? How would you extend this to arbitrary query points rather than the origin?

### P204 - Trapping Rain Water in a 2D Height Grid
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Service
Files: `src/java8/withoutstream/advanced/P204_TrappingRainWater2d.java`
Problem Statement: Given a rectangular non-negative integer height grid, calculate the total units of rain water trapped after flooding from all outside boundaries.
Sample Input and Expected Output:
```text
[[1,4,3,1,3,2],
 [3,2,1,3,2,4],
 [2,3,3,2,3,1]]
```
-> `4`.
Edge Cases: Null or empty grid; ragged rows; negative heights; overflow in totals; grid with no interior cells.
Expected Concepts: Minimum boundary-height priority queue, breadth-first relaxation, visited cells, multi-source flood fill.
Expected Time / Space Complexity: O(rc log(rc)) time and O(rc) auxiliary space.
Key Answer Points: Seed all boundary cells in a min-heap and set their effective boundary height to their own height. Pop the lowest boundary, evaluate neighbors, and add `max(0, effectiveHeight - neighborHeight)` where the neighbor effective height is the boundary maximum of the path.
Common Mistakes: Flooding from only the highest cell; adding water more than once; skipping visited updates; assuming a rectangular grid before validation.
Follow-Up Questions: How would a precomputed boundary model reduce heap operations? How does the 1D trapping-water algorithm differ from this 2D solution?

## Reported Coding-Coverage Additions

### P108 - Reorder a Linked List
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P108_ReorderLinkedList.java`
Problem Statement: Reorder a singly linked list from `L0 -> L1 -> ... -> Ln-1` to `L0 -> Ln-1 -> L1 -> Ln-2 -> ...` in place.
Sample Input and Expected Output: `1 -> 2 -> 3 -> 4 -> 5` -> `1 -> 5 -> 2 -> 4 -> 3`.
Edge Cases: Null head; one or two nodes; repeated values; even and odd lengths; preserve node identity.
Expected Concepts: Slow/fast pointer, list reversal, alternating merge.
Expected Time / Space Complexity: O(n) time and O(1) auxiliary space.
Key Answer Points: Split at the middle, reverse the second half, and merge the two halves one node at a time. Use a slow/fast split that is correct for both even and odd lengths.
Common Mistakes: Losing the middle or tail links during reversal; adding new nodes instead of rewiring existing nodes; mis-merging in even-sized lists.
Follow-Up Questions: How would this be implemented on a doubly linked list? Can it be completed in one pass for streamed input?

### P109 - Min-Stack with Constant-Time Operations
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P109_MinStack.java`
Problem Statement: Implement a stack supporting push, pop, top, and minimum lookup, each in O(1) time.
Sample Input and Expected Output: push `-2`, `0`, `-3`; getMin -> `-3`; pop; top -> `0`; getMin -> `-2`.
Edge Cases: Pop or top on an empty stack; duplicate minima; negative values; integer overflow in auxiliary state.
Expected Concepts: Auxiliary minimum stack, stack invariants, LIFO behavior.
Expected Time / Space Complexity: O(1) per operation and O(n) auxiliary space.
Key Answer Points: Store the minimum for each level or encode pairs/values consistently. Every pop removes the matching minimum state, and duplicate minima must remain represented.
Common Mistakes: Maintaining a single minimum that is lost after popping the minimum value; using a linked stack that does not keep matching levels.
Follow-Up Questions: How could a single-array or encoded-value representation reduce memory? Which operations need thread synchronization?

### P110 - Recent Call Counter Queue
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P110_RecentCallCounter.java`
Problem Statement: Maintain calls at integer timestamps and report how many calls occurred in the inclusive time window `[t-3000, t]`.
Sample Input and Expected Output: ping `1` -> `1`, ping `100` -> `2`, ping `3001` -> `3`, ping `3002` -> `3`.
Edge Cases: Null input; timestamps not increasing; duplicate timestamps; timestamps far apart; integer overflow around 3000.
Expected Concepts: Monotonic queue, inclusive boundary removal, FIFO invariants.
Expected Time / Space Complexity: O(n) amortized time for n calls and O(n) worst-case retained queue space.
Key Answer Points: Append each timestamp and remove expired values from the front while `timestamp < t-3000`. The queue is processed at most once per ping and therefore provides amortized O(1) ping time.
Common Mistakes: Removing on `<= t-3000` when the lower boundary is inclusive; assuming timestamps are nondecreasing when the contract does not say so.
Follow-Up Questions: How would the implementation handle non-monotonic timestamps? What changes for an arbitrary, sliding duration window?

### P111 - Validate a Binary Search Tree
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P111_ValidateBinarySearchTree.java`
Problem Statement: Determine whether every node in a binary tree satisfies the strict BST ordering invariant for its entire left and right subtrees. A null/empty tree is valid, and duplicate values are invalid.
Sample Input and Expected Output: A root `2` with children `1` and `3` -> `true`; root `5`, left `1`, right child of right `4` -> `false`.
Edge Cases: Empty tree; null nodes; duplicate values; integer boundary values; skewed trees.
Expected Concepts: Recursive bounds, inorder traversal, overflow-safe exclusive bounds.
Expected Time / Space Complexity: O(n) time and O(h) auxiliary stack space.
Key Answer Points: Pass an exclusive lower and upper bound through every path; every node must be strictly inside it. In-order traversal is an alternative that verifies a strictly increasing sequence.
Common Mistakes: Checking only a node against its direct children; treating duplicate keys as valid for a strict BST; using exclusive bounds incorrectly.
Follow-Up Questions: How can the check be made iterative? How would non-strict duplicate placement change the invariant?

### P112 - Longest Consecutive Sequence
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P112_LongestConsecutiveSequence.java`
Problem Statement: Return the length of the longest run of consecutive distinct integers contained in an unsorted array of `int` values. Return `0` for null or empty input.
Sample Input and Expected Output: `[100,4,200,1,3,2]` -> `4`.
Edge Cases: Null or empty input; duplicates; negative values; integer boundary values; values represented as `long` if required.
Expected Concepts: Hash set, sequence starts, linear expected traversal.
Expected Time / Space Complexity: O(n) expected time and O(n) auxiliary space.
Key Answer Points: Insert all values, then grow only from values with no predecessor. Increment by one through the set while avoiding integer arithmetic overflow at the representable boundary.
Common Mistakes: Starting every value and repeating sequence work; sorting and calling it O(n) without considering the sorting cost; incrementing past `Integer.MAX_VALUE` in int arithmetic.
Follow-Up Questions: How would duplicate values be handled? Can this be done with a deterministic worst-case structure?

### P113 - Job Sequencing with Unit-Time Slots
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P113_JobsWithDeadlines.java`
Problem Statement: Given jobs with an integer profit and positive integer deadline measured in unit-time slots, ignore invalid jobs with null entries, non-positive profit, or non-positive deadline, and schedule at most one unit-length job per slot at or before its deadline to maximize total profit.
Sample Input and Expected Output: Jobs `(profit=100, deadline=2)`, `(19,1)`, `(27,2)`, `(25,1)`, `(15,3)` -> `142` (at most one job per unit-time slot).
Edge Cases: Null jobs; zero or negative deadlines/profits; deadline beyond the available list; duplicate profits; no schedule capacity.
Expected Concepts: Profit sorting, max heap, greedy slot assignment, disjoint scheduling.
Expected Time / Space Complexity: O(n log n + n alpha(n)) time and O(n) auxiliary space with union by rank and path compression.
Key Answer Points: Sort by profit descending, then schedule each job at the latest available slot no later than its deadline. A max-heap on an alternate formulation or a union-find slot allocator can make assignment efficient. Iterative path compression avoids call-stack limits on long predecessor chains.
Common Mistakes: Sorting by deadline alone; placing a job in slot zero instead of the last legal slot; greedily discarding slots that can be reused.
Follow-Up Questions: How would job durations be handled? Which heap and union-find alternatives preserve the greedy rule?

### P206 - Serialize and Deserialize a Binary Tree
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P206_SerializeBinaryTree.java`
Problem Statement: Convert a binary tree to a lossless string representation and reconstruct the exact tree, including null children and negative values.
Sample Input and Expected Output: Root `1`, children `2` and `3`, `3` left `4` -> a serialized form using explicit null tokens followed by an identical preorder reconstruction.
Edge Cases: Empty tree; null string or malformed serialization; repeated values; negative values; delimiters in string nodes.
Expected Concepts: Preorder traversal, length/value encoding, explicit null markers, parsing state.
Expected Time / Space Complexity: O(n) time and O(n) serialized/output space.
Key Answer Points: Choose an unambiguous framing contract. Preorder plus explicit null markers is sufficient, and deserialization consumes tokens in the same traversal order.
Common Mistakes: Using comma splits that break values or lack escape framing; treating null nodes as omitted; serializing only values and losing left/right position.
Follow-Up Questions: How would a level-order format differ? How should corrupted input be reported?

### P207 - Largest Rectangle in a Histogram
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P207_LargestRectangleHistogram.java`
Problem Statement: Return the area of the largest rectangle in a histogram with non-negative integer heights.
Sample Input and Expected Output: `[2,1,5,6,2,3]` -> `10`.
Edge Cases: Null or empty heights; all zero or equal heights; negative values; integer overflow in area; one bar.
Expected Concepts: Monotonic stack, left/right span, sentinel boundary, width calculation.
Expected Time / Space Complexity: O(n) time and O(n) auxiliary space.
Key Answer Points: Push indices whose heights form a nondecreasing stack. On a lower bar, pop a taller bar and compute its width using the previous lower boundary and current index; use a sentinel to flush remaining bars.
Common Mistakes: Computing area only for an individual bar; forgetting width at the end; overflowing `int * int`.
Follow-Up Questions: How does this relate to the maximal rectangle in a binary matrix? How can it be streamed with one pass?

### P208 - Trapping Rain Water in a 1D Elevation Map
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P208_TrappingRainWater.java`
Problem Statement: Calculate units of water trapped between elevations after rain.
Sample Input and Expected Output: `[0,1,0,2,1,0,1,3,2,1,2,1]` -> `6`.
Edge Cases: Null or empty input; fewer than three bars; negative elevations; duplicate maximum values; overflow in totals.
Expected Concepts: Two pointers or monotonic state, left/right maximum invariants.
Expected Time / Space Complexity: O(n) time and O(1) auxiliary space for the two-pointer variant.
Key Answer Points: Keep left and right boundaries and process the shorter side, because the shorter boundary is sufficient to determine trapped water at that position. Update the matching maximum after each calculation.
Common Mistakes: Adding water against the wrong boundary; processing equal boundaries twice; assuming zero minimum even for negative elevations.
Follow-Up Questions: How does the left/right precomputation variant differ? How would this extend to a 2D grid?

### P209 - Minimum Window Subsequence
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Files: `src/java8/withoutstream/advanced/P209_MinimumWindowSubsequence.java`
Problem Statement: For strings `s1` and `s2`, return the shortest contiguous substring of `s1` that contains `s2` as a subsequence.
Sample Input and Expected Output: `s1="abcdebdde"`, `s2="bde"` -> `"bcde"`.
Edge Cases: Null or empty strings; s2 longer than s1; no window; repeated characters; Unicode code-point semantics.
Expected Concepts: Dynamic programming or two-pass subsequence scanning, tie-breaking, substring boundaries.
Expected Time / Space Complexity: O(mn) time and O(n) auxiliary space for a dynamic-programming variant.
Key Answer Points: Track the latest possible start for each prefix of s2 and when s2 is completed, backtrack or maintain a start-position table to obtain the shortest ending window.
Common Mistakes: Replacing subsequence matching with substring matching; accepting a longer window when ties exist; scanning with unbounded backtracking.
Follow-Up Questions: How can the two-pass linear-state algorithm handle exact tie rules? How would `k` different patterns change the design?

### P210 - Minimum Number of Refueling Stops
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P210_MinimumRefuelingStops.java`
Problem Statement: Given a starting fuel and a target distance with sorted stations `(position, fuel)`, return the minimum refueling stops needed to reach the target or an explicit no-route result.
Sample Input and Expected Output: start `10`, target `100`, stations `[(10,60),(20,30),(30,30),(60,40)]` -> `2`.
Edge Cases: Null or unsorted stations; start fuel insufficient; duplicate or negative positions/fuel; overflow in fuel or distance; no route.
Expected Concepts: Greedy maximum-available fuel, max heap, reached distance invariant.
Expected Time / Space Complexity: O(n log n) time and O(n) auxiliary space.
Key Answer Points: As the reached distance grows, add every station crossed to a max-heap and, when the next station or target is unreachable, refuel from the heap's largest available fuel. Repeat only until the target is reachable.
Common Mistakes: Stopping at the nearest station rather than considering later distance; forgetting to add the current station before calculating reachability; using integer overflow in reached distance.
Follow-Up Questions: How would a lower-fuel station alter the greedy choice? Could a dynamic program be required with capacity or route constraints?

### P213 - Longest Substring with at Least K Repeating Characters
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Files: `src/java8/withoutstream/advanced/P213_LongestSubstringKRepeats.java`
Problem Statement: Return the maximum length of a substring in which every character occurs at least `k` times.
Sample Input and Expected Output: `"aaabb"`, `k=3` -> `3`; `"ababbc"`, `k=2` -> `5`.
Edge Cases: Null or empty string; k <= 0 or k > string length; one-character strings; repeated and unrepeated characters; Unicode code-point policy.
Expected Concepts: Frequency map or array, divide and conquer, recursive segment exclusion, hash-map alternative.
Expected Time / Space Complexity: O(n) to O(n log n) expected/typical depending on implementation and bounded character domain; O(n) auxiliary space.
Key Answer Points: Split at characters that occur fewer than k times in the current segment, since such characters cannot belong to a valid substring. Recursively evaluate each maximal segment or use a sliding-window variant bounded by the character alphabet.
Common Mistakes: Counting the whole string frequency and returning a substring that contains an excluded character; handling k=1 inconsistently; comparing code units instead of a clearly defined Unicode unit.
Follow-Up Questions: How would a sliding-window solution make the character-domain bound explicit? How does recursion depth behave on adversarial input?

