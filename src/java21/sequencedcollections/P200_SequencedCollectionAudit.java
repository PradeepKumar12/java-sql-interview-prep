// Problem: Audit the first and last elements of a sequenced collection and remove a matching suffix.
// Approach: Expose first/last through Optional, remove the last element through the SequencedCollection API,
//           and copy reversed() into a snapshot for reporting.
// Time: O(1) for first/last/removal on typical ArrayList/LinkedHashSet; O(n) for the reversed snapshot.
// Space: O(n) auxiliary for the reversed reporting snapshot.
package java21.sequencedcollections;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.SequencedCollection;

/**
 * Audits collections that expose a meaningful encounter order.
 * This utility does not guarantee encounter order for unordered implementations.
 */
public class P200_SequencedCollectionAudit {

    private P200_SequencedCollectionAudit() {
    }

    public static Optional<String> first(SequencedCollection<String> collection) {
        requireCollection(collection);
        return collection.isEmpty()
                ? Optional.empty()
                : Optional.ofNullable(collection.getFirst());
    }

    public static Optional<String> last(SequencedCollection<String> collection) {
        requireCollection(collection);
        return collection.isEmpty()
                ? Optional.empty()
                : Optional.ofNullable(collection.getLast());
    }

    public static boolean removeLastIfMatches(
            SequencedCollection<String> collection,
            String suffix) {
        requireCollection(collection);
        if (suffix == null) {
            throw new IllegalArgumentException("suffix must not be null");
        }
        if (collection.isEmpty()) {
            return false;
        }
        if (suffix.equals(collection.getLast())) {
            collection.removeLast();
            return true;
        }
        return false;
    }

    public static List<String> reversedSnapshot(SequencedCollection<String> collection) {
        requireCollection(collection);
        SequencedCollection<String> reversedView = collection.reversed();
        List<String> snapshot = new ArrayList<>(reversedView.size());
        snapshot.addAll(reversedView);
        return snapshot;
    }

    private static void requireCollection(SequencedCollection<String> collection) {
        if (collection == null) {
            throw new IllegalArgumentException("collection must not be null");
        }
    }

    private static void printAudit(SequencedCollection<String> collection, String suffix) {
        Optional<String> first = first(collection);
        System.out.println("First: " + (first.isPresent() ? first.get() : "null"));

        removeLastIfMatches(collection, suffix);

        Optional<String> last = last(collection);
        System.out.println("Last: " + (last.isPresent() ? last.get() : "null"));
        System.out.println("Reversed: " + reversedSnapshot(collection));
    }

    private static void runEdgeChecks() {
        SequencedCollection<String> empty = new ArrayList<>();
        if (first(empty).isPresent() || last(empty).isPresent()) {
            throw new AssertionError("Empty collection must have no first or last element");
        }
        if (removeLastIfMatches(empty, "audit-3")) {
            throw new AssertionError("Removing from an empty collection must return false");
        }

        SequencedCollection<String> nullableElements = new ArrayList<>(
                Arrays.asList(null, "middle", null));
        if (first(nullableElements).isPresent() || last(nullableElements).isPresent()) {
            throw new AssertionError("Null endpoints must be represented by Optional.empty()");
        }

        SequencedCollection<String> list = new ArrayList<>(Arrays.asList(
                "audit-1", "audit-1", "audit-3"));
        if (!removeLastIfMatches(list, "audit-3")) {
            throw new AssertionError("Matching suffix removal failed");
        }
        if (list.size() != 2) {
            throw new AssertionError("Matching suffix removal failed");
        }
        if (removeLastIfMatches(list, "missing") || list.size() != 2) {
            throw new AssertionError("Missing suffix must leave the list unchanged");
        }

        SequencedCollection<String> set = new LinkedHashSet<>(Arrays.asList(
                "audit-1", "audit-1", "audit-3"));
        if (set.size() != 2) {
            throw new AssertionError("LinkedHashSet duplicates must be represented once");
        }
        if (!removeLastIfMatches(set, "audit-3") || set.size() != 1) {
            throw new AssertionError("LinkedHashSet suffix removal failed");
        }

        SequencedCollection<String> backing = new ArrayList<>(Arrays.asList("b", "c"));
        List<String> snapshot = reversedSnapshot(backing);
        backing.addLast("d");
        if (!snapshot.equals(Arrays.asList("c", "b"))
                || backing.size() != 3) {
            throw new AssertionError("Reversed snapshot must be detached from the backing collection");
        }
    }

    public static void main(String[] args) {
        SequencedCollection<String> audit =
                new ArrayList<>(Arrays.asList("audit-1", "audit-2", "audit-3"));
        printAudit(audit, "audit-3");

        runEdgeChecks();
    }
}
