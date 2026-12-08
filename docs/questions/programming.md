# Programming Questions

Each listed sub-topic has Basic, Intermediate, and Advanced coverage. Coding questions are pending implementation; output-based snippets have not been run.

## String

### P001 - Reverse a String by Unicode Code Point
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P001_ReverseStringByCodePoint.java`
Problem Statement: Implement a method that reverses a Java string by Unicode code point, rather than splitting a surrogate pair. Preserve every code point exactly once.
Sample Input and Expected Output: `"Java"` -> `"avaJ"`; `"A😀B"` -> `"B😀A"`.
Edge Cases: Null input should be rejected explicitly; empty and one-code-point strings are unchanged; supplementary characters remain intact.
Expected Concepts: `codePointAt`, `Character.charCount`, `appendCodePoint`, reverse traversal.
Expected Time / Space Complexity: O(n) time and O(n) additional space, where n is the UTF-16 length.
Follow-Up Questions: How does this differ from reversing `char` values? How would you reverse grapheme clusters?

### P114 - Longest Palindromic Substring
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P114_LongestPalindromicSubstring.java`
Problem Statement: Return the longest contiguous palindromic substring of a non-null Java string. If several longest substrings exist, return the leftmost one. Treat characters as UTF-16 code units.
Sample Input and Expected Output: `"babad"` -> `"bab"`; `"cbbd"` -> `"bb"`.
Edge Cases: Null input is rejected; empty input returns `""`; one code unit; all identical code units; multiple longest answers use the leftmost.
Expected Concepts: Expand-around-center technique, odd and even centers, substring boundaries, deterministic tie-breaking.
Expected Time / Space Complexity: O(n²) time and O(1) auxiliary space, excluding the returned substring.
Follow-Up Questions: How would you support Unicode code points instead of UTF-16 code units? Can a linear-time algorithm improve the worst-case bound?

### Q-PROG-STRING-001 - String Immutability and Method Calls
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What does this program print, and why?
```java
public class StringCalls {
    public static void main(String[] args) {
        String value = "java";
        value.concat("8");
        System.out.println(value);
        System.out.println(value.toUpperCase());
    }
}
```
Output: not verified
Key Answer Points: `String` is immutable; `concat` returns a new value that is discarded. `toUpperCase` also returns a new string, which is passed directly to `println`.
Common Mistakes: Assuming `concat` mutates `value`; confusing a returned value with an in-place operation.
Follow-Up Questions: How would `StringBuilder` change this example? Why can default-locale case conversion be risky for identifiers?

### Q-PROG-STRING-002 - Unicode-Safe Search in a Production Feature
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A multilingual search feature lowercases and reverses user text by iterating over `char` values. Some emoji and accented text are corrupted or fail to match. How would you investigate and redesign the text handling?
Key Answer Points: Clarify whether matching is by code point, normalized text, or user-perceived grapheme; avoid treating each UTF-16 code unit as a character; consider Unicode normalization and locale-independent identifier handling; test supplementary characters and combining marks; do not assume code-point reversal preserves grapheme clusters.
Common Mistakes: Claiming `char` always represents a complete character; applying the process locale to machine identifiers; fixing only the observed emoji.
Follow-Up Questions: When is `Locale.ROOT` appropriate? What Java APIs or libraries can handle grapheme boundaries?

### P216 - Minimum Window Substring with Multiplicity
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P216_MinimumWindowSubstring.java`
Problem Statement: Return the shortest contiguous substring of `s` containing every character in `t` with at least its multiplicity. Matching is case-sensitive and uses UTF-16 code units. If equal-length windows exist, return the leftmost; return an empty string when no window exists.
Sample Input and Expected Output: `s = "ADOBECODEBANC"`, `t = "ABC"` -> `"BANC"`; `s = "aab"`, `t = "aa"` -> `"aa"`.
Edge Cases: Null inputs are rejected; empty `t` returns `""`; empty `s`; `t` longer than `s`; repeated required characters; no valid window; equal-length candidate windows.
Expected Concepts: Sliding window, frequency counts, multiplicity tracking, shrinking a valid window, tie-breaking.
Expected Time / Space Complexity: O(|s| + |t|) time and O(u) auxiliary space, where u is the number of distinct required characters.
Follow-Up Questions: How would the contract change for Unicode code points or case-insensitive matching? How could you return the start and end indices without creating a substring?

## Array

### P002 - Find the Second-Largest Distinct Array Value
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P002_SecondLargestDistinctValue.java`
Problem Statement: Return the second-largest distinct integer in an array using a single pass and constant auxiliary space. Define a clear result for inputs without two distinct values.
Sample Input and Expected Output: `[8, 3, 8, 5]` -> `5`.
Edge Cases: Null and empty input; one element; all values equal; negative values; integer minimum and maximum.
Expected Concepts: Array traversal, distinctness, boundary values, sentinel-free result handling.
Expected Time / Space Complexity: O(n) time and O(1) auxiliary space.
Follow-Up Questions: How would you return both the largest and second-largest values? How would sorting change the complexity?

### Q-PROG-ARRAY-001 - Array References and Mutation
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What does this program print? Explain the reference relationship.
```java
import java.util.Arrays;

public class ArrayAlias {
    public static void main(String[] args) {
        int[] first = {2, 4};
        int[] second = first;
        second[0] = 9;
        first = Arrays.copyOf(first, first.length);
        second[1] = 7;
        System.out.println(Arrays.toString(first));
        System.out.println(Arrays.toString(second));
    }
}
```
Output: not verified
Key Answer Points: Before the copy, both variables reference the same array. After `first` is reassigned, `second` still points to the original array; later mutation through `second` does not affect the copy.
Common Mistakes: Treating array assignment as a deep copy; assuming reassignment changes the object referenced by another variable.
Follow-Up Questions: How would you copy a two-dimensional array deeply? What are the risks of returning an internal mutable array?

### Q-PROG-ARRAY-002 - Safe Batch Processing of Mutable Arrays
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A batch-processing API accepts arrays and sometimes sorts or edits them in place. Callers report that unrelated workflows observe changed values. How would you diagnose and correct the ownership problem without unnecessary copying?
Key Answer Points: Trace aliases across API boundaries; define whether methods mutate or return new arrays; document ownership; copy at a boundary when isolation is required; consider memory and throughput costs; add tests proving both intended mutation and isolation behavior.
Common Mistakes: Blindly copying every array; assuming `final` makes array contents immutable; changing behavior without checking callers.
Follow-Up Questions: What alternatives exist for exposing read-only data? How would you test for accidental aliasing?

## Number

### P003 - Count Decimal Digits Without String Conversion
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P003_CountDecimalDigits.java`
Problem Statement: Count the base-10 digits of a `long` without converting it to a string. Count zero as one digit and ignore a leading minus sign.
Sample Input and Expected Output: `-8042` -> `4`; `0` -> `1`.
Edge Cases: Zero; negative values; `Long.MIN_VALUE`, whose positive magnitude cannot be represented as a `long`.
Expected Concepts: Integer division, remainder, overflow-aware handling.
Expected Time / Space Complexity: O(d) time and O(1) space for d decimal digits.
Follow-Up Questions: How can `Long.MIN_VALUE` be handled safely? How would the algorithm change for another radix?

### Q-PROG-NUMBER-001 - Integer Division and Numeric Promotion
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What values are printed, and which expression performs floating-point division?
```java
public class Division {
    public static void main(String[] args) {
        int whole = 7 / 2;
        double promotedAfter = 7 / 2;
        double floating = 7 / 2.0;
        System.out.println(whole);
        System.out.println(promotedAfter);
        System.out.println(floating);
    }
}
```
Output: not verified
Key Answer Points: Division is performed using the operand types before assignment. Assigning an integer-division result to `double` does not restore the discarded fraction; a floating-point operand is needed.
Common Mistakes: Assuming the destination type controls the division; overlooking integer truncation.
Follow-Up Questions: What happens with negative integer division in Java? How should a financial calculation represent decimal values?

### Q-PROG-NUMBER-002 - Choosing Numeric Types for Imported Counts
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A service aggregates counts from imported files. Rarely, totals wrap to negative values and downstream thresholds trigger incorrectly. What changes would you make to locate and prevent the problem?
Key Answer Points: Identify each input and accumulator type; check parsing and intermediate arithmetic for overflow; use a wider type only where its range is sufficient; consider `Math.addExact` for detecting overflow; validate domain limits and report invalid records explicitly; test boundary values.
Common Mistakes: Changing only the final result variable; treating every parse or overflow error as zero; assuming `long` cannot overflow.
Follow-Up Questions: When would `BigInteger` be justified? How would you preserve useful diagnostics for a malformed batch?

## Math

### P004 - Compute the Greatest Common Divisor
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P004_GreatestCommonDivisor.java`
Problem Statement: Implement the Euclidean algorithm to find the greatest common divisor of two non-negative integers.
Sample Input and Expected Output: `(54, 24)` -> `6`.
Edge Cases: Either input is zero; both inputs are zero (define the result); negative inputs should be rejected or handled by an explicit contract.
Expected Concepts: Remainder, loop invariants, termination.
Expected Time / Space Complexity: O(log(min(a, b))) time and O(1) space.
Follow-Up Questions: How would you extend the method to signed `long` values safely? How is GCD used to compute an LCM?

### Q-PROG-MATH-001 - Truncating Division Versus Floor Division
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What does this Java 8 program print? Explain why the two quotient operations differ.
```java
public class DivisionRules {
    public static void main(String[] args) {
        System.out.println(-7 / 3);
        System.out.println(Math.floorDiv(-7, 3));
        System.out.println(Math.floorMod(-7, 3));
    }
}
```
Output: not verified
Key Answer Points: Integer `/` truncates toward zero. `Math.floorDiv` rounds toward negative infinity, and `floorMod` is defined consistently with floor division.
Common Mistakes: Assuming `/` is mathematical floor for negative operands; applying `%` and `floorMod` interchangeably without checking the sign contract.
Follow-Up Questions: Which operation is useful for mapping negative offsets into a repeating cycle? What invariant relates quotient, divisor, and remainder?

### Q-PROG-MATH-002 - Overflow in Geometric Calculations
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A coordinate service compares squared distances using `dx * dx + dy * dy` in `int`. Large but valid coordinates cause incorrect ordering. How would you correct the calculation and test it?
Key Answer Points: Widen operands before multiplication; establish coordinate bounds and whether `long` is sufficient; use `Math.hypot` when a distance value is needed and floating-point semantics are acceptable; test extremes and overflow boundaries; avoid narrowing a computed result without validation.
Common Mistakes: Casting only after the overflowing multiplication; assuming a wider type guarantees safety for all possible inputs.
Follow-Up Questions: When is squared distance preferable to computing a square root? How would exact arithmetic requirements affect the design?

## Recursion

### P005 - Sum the First n Non-Negative Integers Recursively
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P005_RecursiveSum.java`
Problem Statement: Implement a recursive method that returns the sum from zero through n. Reject negative input and define behavior for zero.
Sample Input and Expected Output: `4` -> `10`; `0` -> `0`.
Edge Cases: Negative input; zero; sufficiently large input for result overflow or stack depth.
Expected Concepts: Base case, recursive case, termination, integer overflow.
Expected Time / Space Complexity: O(n) time and O(n) call-stack space.
Follow-Up Questions: Can the sum be calculated iteratively? Why does Java not guarantee tail-call elimination?

### Q-PROG-RECURSION-001 - Evaluation Order in Recursion
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What sequence of values does this program print? Identify which print occurs before and after the recursive call.
```java
public class RecursiveTrace {
    static void trace(int n) {
        if (n == 0) {
            return;
        }
        System.out.print(n);
        trace(n - 1);
        System.out.print(n);
    }

    public static void main(String[] args) {
        trace(3);
    }
}
```
Output: not verified
Key Answer Points: Statements before the recursive call run while descending; statements after it run while calls return. The base case stops further calls.
Common Mistakes: Reading the method as if both prints occur before recursion; forgetting the base case.
Follow-Up Questions: How would adding separators make the trace clearer? What is the maximum stack depth for this input?

### Q-PROG-RECURSION-002 - Stack Overflow in Deep Input
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A recursive traversal works on ordinary nested documents but intermittently throws `StackOverflowError` on customer data. How would you make the traversal reliable while retaining its required order?
Key Answer Points: Reproduce with deeply nested input; estimate or measure depth; translate recursion to an explicit stack or queue while preserving traversal order; define depth and cycle policies for the data model; test degenerate and broad structures; avoid relying on a larger thread stack as the only fix.
Common Mistakes: Catching `StackOverflowError` as routine control flow; assuming balanced input; switching to iteration without preserving traversal semantics.
Follow-Up Questions: When is an explicit stack not equivalent to recursion? How could a depth limit be surfaced to callers?

## Searching

### P006 - Find the First Occurrence in a Sorted Array
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P006_FirstOccurrenceBinarySearch.java`
Problem Statement: Given a sorted integer array that may contain duplicates, return the index of the first occurrence of a target, or `-1` if absent.
Sample Input and Expected Output: `[1, 2, 2, 2, 5]`, target `2` -> `1`.
Edge Cases: Empty array; target at either boundary; absent target; all values equal; null input.
Expected Concepts: Binary search, loop invariants, duplicate handling.
Expected Time / Space Complexity: O(log n) time and O(1) space.
Follow-Up Questions: How would you return the insertion point? How would you search a rotated sorted array?

### Q-PROG-SEARCHING-001 - Binary Search Insertion Point
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What does this program print, and how is the negative result from `Arrays.binarySearch` interpreted?
```java
import java.util.Arrays;

public class SearchResult {
    public static void main(String[] args) {
        int[] values = {1, 3, 5};
        System.out.println(Arrays.binarySearch(values, 4));
    }
}
```
Output: not verified
Key Answer Points: The array must be sorted; when no match exists, the result encodes the insertion point as `-(insertionPoint) - 1`.
Common Mistakes: Treating every negative return as the insertion point directly; using the method on unsorted input.
Follow-Up Questions: How do you decode the insertion point? What does the API guarantee when duplicate matches exist?

### Q-PROG-SEARCHING-002 - Search Latency Regression
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A lookup endpoint regresses from near-logarithmic to linear latency after a data refresh. What evidence would you gather and what invariants would you verify before changing the search algorithm?
Key Answer Points: Verify data size and actual search path; check whether sortedness is preserved through refresh and comparator consistency; profile preprocessing versus lookup costs; validate key distribution and duplicates; add invariant checks or targeted tests; choose a different index only after measuring workload and update cost.
Common Mistakes: Blaming binary search without checking sorted input; benchmarking only a tiny dataset; ignoring index construction and update costs.
Follow-Up Questions: When is a hash index a better fit? How do duplicates affect an index contract?

## Sorting

### P007 - Implement Insertion Sort
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P007_InsertionSort.java`
Problem Statement: Sort an integer array in ascending order in place using insertion sort.
Sample Input and Expected Output: `[5, 2, 4, 1]` -> `[1, 2, 4, 5]`.
Edge Cases: Null and empty arrays; one element; duplicates; already sorted and reverse-sorted input.
Expected Concepts: In-place algorithms, shifting, loop invariants.
Expected Time / Space Complexity: O(n²) worst-case time, O(n) best-case time, and O(1) auxiliary space.
Follow-Up Questions: Is insertion sort stable? When can it outperform asymptotically faster sorts?

### P217 - Introspective Sort for Integer Arrays
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Files: `src/java8/withoutstream/advanced/P217_IntrospectiveSort.java`
Problem Statement: Implement in-place ascending introspective sort for an integer array. Begin with quicksort partitioning, switch to heapsort when the recursion depth exceeds a logarithmic limit, and use insertion sort for small partitions. The result must be correct for all inputs and must not rely on randomized pivots for its worst-case bound.
Sample Input and Expected Output: `[9, 1, 5, 1, -3, 8]` -> `[-3, 1, 1, 5, 8, 9]`.
Edge Cases: Null and empty arrays; one element; already sorted or reverse-sorted input; all-equal values; many duplicates; integer minimum and maximum values.
Expected Concepts: Quicksort partitioning, depth limit, heapsort fallback, insertion-sort cutoff, in-place recursion.
Expected Time / Space Complexity: O(n log n) worst-case time and O(log n) auxiliary stack space.
Follow-Up Questions: How would you select the depth limit and small-partition cutoff? How would stability or generic comparators change the design?

### Q-PROG-SORTING-001 - Stable Sorting of Equal Keys
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What is the expected relative order of equal-salary employees after this stable sort? Explain which input order is retained.
```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StableSort {
    static class Employee {
        final String name;
        final int salary;
        Employee(String name, int salary) {
            this.name = name;
            this.salary = salary;
        }
    }

    public static void main(String[] args) {
        List<Employee> employees = new ArrayList<Employee>();
        employees.add(new Employee("Mia", 50));
        employees.add(new Employee("Noah", 40));
        employees.add(new Employee("Ava", 50));
        employees.sort(Comparator.comparingInt(e -> e.salary));
        for (Employee employee : employees) {
            System.out.print(employee.name + " ");
        }
    }
}
```
Output: not verified
Key Answer Points: Java's `List.sort` is stable; employees with comparator-equal salaries retain their original relative order. The comparator orders by salary only.
Common Mistakes: Assuming stability means equal-key elements become sorted by another field; adding an unintended tie-breaker.
Follow-Up Questions: Which Java sorting APIs guarantee stability? How can a secondary sort key be added intentionally?

### Q-PROG-SORTING-002 - Sorting at Scale
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A nightly job sorts millions of records and occasionally exceeds its memory budget. How would you decide between in-memory sorting, external sorting, and maintaining ordered data incrementally?
Key Answer Points: Measure record size, available memory, input size, stability requirements, and update frequency; profile allocation and copying; external-sort through bounded chunks and merge when data exceeds memory; account for I/O and failure recovery; validate ordering and tie behavior.
Common Mistakes: Choosing an algorithm based only on asymptotic time; assuming in-memory sorting will fit because the element count seems modest.
Follow-Up Questions: How would you make a multi-pass external sort restartable? What role does comparator consistency play?

## Bit Manipulation

### P008 - Count Set Bits in an Integer
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P008_CountSetBits.java`
Problem Statement: Count the set bits in a 32-bit integer using bit operations. Treat negative inputs as their two's-complement 32-bit representation.
Sample Input and Expected Output: `11` -> `3`; `-1` -> `32`.
Edge Cases: Zero; one-bit values; negative values; all bits set.
Expected Concepts: Bit masks, unsigned shift, two's-complement representation.
Expected Time / Space Complexity: O(w) time and O(1) space, where w is the 32-bit word width.
Follow-Up Questions: How does Brian Kernighan's method reduce work for sparse values? What does `Integer.bitCount` provide?

### Q-PROG-BIT-001 - Shift Operator Precedence
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What value is printed? Add parentheses to show how Java groups the expression.
```java
public class ShiftPrecedence {
    public static void main(String[] args) {
        int value = 1 << 3 + 1;
        System.out.println(value);
    }
}
```
Output: not verified
Key Answer Points: Additive operators have higher precedence than shift operators, so the addition is grouped before the shift.
Common Mistakes: Reading the expression left-to-right without applying precedence; confusing `<<` with a multiplication operator for all values.
Follow-Up Questions: What is the difference between `>>` and `>>>` for negative values? How can parentheses improve bit-mask readability?

### Q-PROG-BIT-002 - Permission Mask Bugs
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: A service stores permissions as integer bit masks. A newly added permission unexpectedly grants access to an unrelated feature. How would you investigate and prevent recurrence?
Key Answer Points: Audit assigned bit positions and mask construction; use named constants or enums with explicit masks; check signed shifts and operator precedence; test combination, membership, removal, and serialization; define compatibility rules for persisted masks; consider a set representation if extensibility/readability outweighs compactness.
Common Mistakes: Reusing a bit position; checking equality instead of mask membership; changing an existing persisted bit assignment.
Follow-Up Questions: How should unknown future bits be handled? When is `EnumSet` preferable?

## Two Pointer

### P009 - Find a Pair with a Target Sum in a Sorted Array
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P009_TwoSumSortedArray.java`
Problem Statement: Given a sorted integer array and a target, return one pair of distinct indices whose values sum to the target, or indicate no pair exists. Use two pointers.
Sample Input and Expected Output: `[1, 2, 4, 7]`, target `6` -> indices `(1, 2)`.
Edge Cases: Fewer than two elements; duplicates; negative values; sum overflow; multiple valid pairs.
Expected Concepts: Sorted order, converging pointers, overflow-safe comparison.
Expected Time / Space Complexity: O(n) time and O(1) auxiliary space.
Follow-Up Questions: How would you return all unique value pairs? How would you solve it for unsorted input?

### P115 - Count Triplets Below a Target
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P115_CountTripletsBelowTarget.java`
Problem Statement: Given a sorted integer array and a long target, count index triplets `(i, j, k)` with `i < j < k` whose values sum to less than the target. Count distinct index combinations even when values are duplicated. Use a two-pointer scan after fixing the first index. Return the count as a long and throw `ArithmeticException` if it cannot be represented.
Sample Input and Expected Output: `[-2, 0, 1, 3]`, target `2` -> `2`.
Edge Cases: Null input is rejected; fewer than three values returns `0`; duplicate values count by index combination; negative values; sums must not overflow int; count overflow throws `ArithmeticException`.
Expected Concepts: Sorted-array invariant, fixed index with converging pointers, combinatorial counting, overflow-safe arithmetic.
Expected Time / Space Complexity: O(n²) time and O(1) auxiliary space.
Follow-Up Questions: How would you count triplets whose sum is exactly the target? How would you adapt the method when the input is not sorted?

### Q-PROG-TWOPOINTER-001 - Converging Pointers
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What pair is printed? Explain why moving the left pointer is safe when the current sum is too small.
```java
public class PairScan {
    public static void main(String[] args) {
        int[] values = {1, 2, 4, 7, 9};
        int target = 11;
        int left = 0;
        int right = values.length - 1;
        while (left < right) {
            int sum = values[left] + values[right];
            if (sum == target) {
                System.out.println(values[left] + "," + values[right]);
                break;
            }
            if (sum < target) {
                left++;
            } else {
                right--;
            }
        }
    }
}
```
Output: not verified
Key Answer Points: The array is sorted. If the sum is too small, pairing the same left value with any smaller right value cannot increase the sum, so advancing left is safe.
Common Mistakes: Applying the argument to unsorted input; moving both pointers after every comparison.
Follow-Up Questions: What changes if the target is a `long`? How do you avoid returning the same array element twice?

### Q-PROG-TWOPOINTER-002 - Removing Duplicates In Place
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Question: A data pipeline removes duplicates from sorted records using two pointers but sometimes overwrites values that are still needed. How would you define and verify the invariant?
Key Answer Points: Specify the sorted-input precondition and logical output length; maintain a write pointer only for unique values and a read pointer scanning input; prove the prefix before write is the deduplicated result; test empty, singleton, all-equal, and all-distinct inputs; clarify whether unused tail values matter.
Common Mistakes: Returning the original array length; advancing the write pointer for every element; silently sorting unsorted input when the contract says sorted.
Follow-Up Questions: How would you adapt it to remove values occurring more than k times? What changes for streaming input?

## Sliding Window

### P010 - Maximum Sum of a Fixed-Size Window
Status: Completed
Java Version: 8
Difficulty / Experience: Basic (0-2 years)
Company Type: Both
Files: `src/java8/withoutstream/basic/P010_MaximumFixedWindowSum.java`
Problem Statement: Return the maximum sum among all contiguous windows of size k in an integer array using a sliding window.
Sample Input and Expected Output: `[2, -1, 4, 3]`, `k = 2` -> `7`.
Edge Cases: Empty array; k less than one or greater than the array length; negative values; sum overflow.
Expected Concepts: Running sums, window boundaries, validation.
Expected Time / Space Complexity: O(n) time and O(1) auxiliary space.
Follow-Up Questions: How would you return the starting index too? How does the method change for a variable-size window?

### Q-PROG-SLIDINGWINDOW-001 - Updating a Fixed Window
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Question: What maximum does this program calculate? Explain the update from one window to the next.
```java
public class WindowSum {
    public static void main(String[] args) {
        int[] values = {2, -1, 4, 3};
        int k = 2;
        int sum = 0;
        for (int i = 0; i < k; i++) {
            sum += values[i];
        }
        int maximum = sum;
        for (int right = k; right < values.length; right++) {
            sum += values[right] - values[right - k];
            maximum = Math.max(maximum, sum);
        }
        System.out.println(maximum);
    }
}
```
Output: not verified
Key Answer Points: The running total adds the newly included value and removes the value that leaves the window. Each array element is processed a constant number of times.
Common Mistakes: Removing the wrong outgoing index; initializing the maximum to zero when all valid windows can be negative.
Follow-Up Questions: What should happen when k is invalid? Why might the sum need to be `long`?

### Q-PROG-SLIDINGWINDOW-002 - Rolling Metrics with Late Events
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Question: An API reports a rolling count of events over the last five minutes. Events may arrive late and out of order, and traffic can spike. Would a fixed-size index window be sufficient? Describe a robust design.
Key Answer Points: Distinguish event-time from processing-time semantics; use timestamps and an explicit retention/expiration policy; handle late arrivals and clock skew; select a time-window data structure or time-bucket aggregation; bound memory and define concurrency behavior; test boundary timestamps and burst loads.
Common Mistakes: Treating a time window as a fixed number of array entries; discarding late events without a documented policy; ignoring synchronization and retention costs.
Follow-Up Questions: What accuracy trade-offs arise with bucketed counts? How would the design change for distributed ingestion?

## Intermediate Coding Additions

### P100 - Three-Way Partition Quick Sort
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P100_ThreeWayQuickSort.java`
Problem Statement: Sort an integer array in place using a three-way partition (Dutch National Flag style) so that values lower than the pivot come first, pivot values next, and greater values last. Recurse only on the lower and upper regions and handle equal elements efficiently.
Sample Input and Expected Output: `[3, -1, 3, 2, -1, 3]` -> `[-1, -1, 2, 3, 3, 3]`.
Edge Cases: Null input; empty input; one element; all elements equal; all elements distinct; avoid integer overflow in index calculations.
Expected Concepts: In-place partitioning, randomized or deterministic pivot choice, recursion, handling duplicates.
Expected Time / Space Complexity: O(n log n) average time and O(log n) average auxiliary stack space; O(n^2) time and O(n) stack space in the worst case if pivot selection is poor.
Key Answer Points: Partition indices should maintain the invariant that all elements before low are lower, low through i - 1 are equal, and i through high are unexamined. The recursion may improve average behavior but is not guaranteed to avoid quadratic work without good pivot selection.
Common Mistakes: Recursing on the equal region; swapping without advancing indices; infinite recursion when the pivot region is not reduced.
Follow-Up Questions: How would random pivot selection change the analysis? How could tail-recursion or iteration reduce stack growth?

### P101 - Longest Subarray with At Most K Distinct Values
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P101_LongestSubarrayAtMostKDistinct.java`
Problem Statement: Return the length of the longest contiguous subarray that contains at most k distinct integer values.
Sample Input and Expected Output: `[1, 2, 1, 3, 2, 1]`, `k = 2` -> `3`.
Edge Cases: Null input; empty input; k <= 0; k greater than the number of distinct values; negative values and zero; duplicate values.
Expected Concepts: Sliding window, frequency map, left-window contraction, ties.
Expected Time / Space Complexity: O(n) time and O(k) auxiliary space.
Key Answer Points: Expand the right boundary and remove each outgoing value from the frequency map when its count reaches zero. Maintain the left boundary as the minimum index that permits at most k distinct values, and track the best right-left+1 length.
Common Mistakes: Leaving stale zero-count entries in the map; counting every element instead of distinct values; failing to validate k before scanning.
Follow-Up Questions: How would the solution return the subarray instead of only its length? How would it change for exactly k distinct values?

## Advanced Coding Additions

### P200 - Minimum Time to Complete Processing Tasks
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Product
Files: `src/java8/withoutstream/advanced/P200_MinimumTaskProcessingTime.java`
Problem Statement: Given a non-empty array of positive integer worker speeds and a non-negative `long` workload, compute the minimum continuous time as workload divided by the sum of the worker speeds. Return `-1.0` for null/empty or invalid input, including negative workload, non-positive speed, or overflowing aggregate speed.
Sample Input and Expected Output: Speeds `[2, 4]`, workload `4` -> `2/3`; workload `5` -> `5/6`; workload `10` -> `5/3`.
Edge Cases: Null or empty inputs; zero or negative speeds; workloads zero or negative; overflow while summing speeds; finite precision in the returned fractional time.
Expected Concepts: Continuous rate aggregation, precise decimal division, input validation.
Expected Time / Space Complexity: O(n) time and O(1) auxiliary space.
Key Answer Points: Workers contribute a combined rate equal to the sum of their speeds, so minimum continuous time is workload divided by that rate. Use a sufficiently precise decimal intermediate and define a tolerance when verifying the returned double. Zero workload has valid answer zero after input validation.
Common Mistakes: Rounding time up to an integer; using binary search as though task processing were discrete; overflowing speed totals; comparing approximate floating-point results with exact equality.
Follow-Up Questions: How would the model change if tasks were indivisible and each worker could process only whole tasks?

### P201 - Minimum Cost Dijkstra for Weighted Graph
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P201_DijkstraMinimumCost.java`
Problem Statement: Given a directed weighted graph with non-negative `long` edge costs, return the minimum cost from a start vertex to a destination as a `long`, return `-1` for invalid input, negative edges, or no route, and return `0` when start equals destination. Throw `ArithmeticException` if the shortest reachable cost does not fit in `long`.
Sample Input and Expected Output: Edges `(A,B,2), (A,C,5), (B,C,1), (C,D,3)`, start `A`, destination `D` -> `6`.
Edge Cases: Null graph or vertices; start equals destination; negative edges; unreachable destination; duplicate edges; no vertices; shortest reachable cost exceeding `long` range throws `ArithmeticException`.
Expected Concepts: Priority queue, relaxation, settled vertices, adjacency representation.
Expected Time / Space Complexity: O(V + E log(E + 1)) graph/queue operations plus BigInteger arithmetic, and O(V + E) auxiliary space.
Key Answer Points: Reject negative edges explicitly or choose an algorithm supporting negative weights. Store stale queued entries until a distance match confirms settlement. Keep exact BigInteger distances so overflow cannot be mistaken for an unreachable destination; throw `ArithmeticException` only when the actual shortest reachable cost cannot fit the public `long` result.
Common Mistakes: Relaxing with a visited set while stale entries remain; using a queue rather than a priority queue; accepting negative edges in Dijkstra.
Follow-Up Questions: How would you reconstruct the path? How would negative edges change the suitable algorithm?

## Reported Coding-Coverage Additions

### P105 - Search a Row and Column Sorted Matrix
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P105_SearchSortedMatrix.java`
Problem Statement: Given a matrix in which every row and column is sorted in ascending order, return whether a target integer exists.
Sample Input and Expected Output: `[[1,4,7],[3,6,9],[5,8,11]]`, target `8` -> `true`; target `10` -> `false`.
Edge Cases: Null or empty matrix; ragged rows; null rows; negative values; duplicates; target outside the matrix range.
Expected Concepts: Staircase search from the top-right; matrix bounds; two-dimensional array invariants.
Expected Time / Space Complexity: O(m+n) time and O(1) auxiliary space.
Key Answer Points: From the top-right, a value larger than the target eliminates its column and a value smaller eliminates its row. Each step moves in only one direction, so all remaining candidates are considered once.
Common Mistakes: Using a binary search that assumes a flattened, not row-major-only, matrix contract; accessing a ragged row without bounds checks.
Follow-Up Questions: How does complexity change for a matrix sorted row-wise only? Could binary search on each row be preferable in another contract?

### P106 - Modular Exponentiation
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P106_ModularExponentiation.java`
Problem Statement: Return `(base^exponent) mod modulus` for non-negative integers, using exponentiation by squaring and overflow-safe arithmetic.
Sample Input and Expected Output: `base=2`, `exponent=10`, `modulus=1000` -> `24`.
Edge Cases: Modulus 1 or 0; negative or zero base; exponent zero; very large exponent; multiplication overflow.
Expected Concepts: Binary exponentiation, modular reduction, overflow-safe product or alternative representation.
Expected Time / Space Complexity: O(log exponent) time and O(1) auxiliary space.
Key Answer Points: After normalizing the base modulo the modulus, reduce the result and the square of the base after every multiplication. Use `long` for intermediate products or reject inputs that cannot be represented safely.
Common Mistakes: Applying the modulus only at the end; using `Math.pow`; overflowing `int * int`; accepting modulus zero.
Follow-Up Questions: How would the method support a negative base? How can repeated squaring be adapted for a cryptographic-size exponent?

### P107 - Generate Subsets by Recursion and Bit Mask
Status: Completed
Java Version: 8
Difficulty / Experience: Intermediate (2-5 years)
Company Type: Both
Files: `src/java8/withoutstream/intermediate/P107_GenerateDistinctSubsets.java`
Problem Statement: Return all unique subsets of an integer array with duplicates, without emitting the same subset twice.
Sample Input and Expected Output: `[1,2,2]` -> `[[],[1],[1,2],[1,2,2],[2],[2,2]]` in any clearly defined deterministic order.
Edge Cases: Null input; empty array; all duplicates; negative values; zero; duplicate outputs.
Expected Concepts: Sorting, recursion, inclusion/exclusion, duplicate skipping.
Expected Time / Space Complexity: O(n log n + 2^n*n) time and O(n) recursion/output state plus returned output size.
Key Answer Points: Sort a copy, recursively choose the next index, and, after choosing a value, skip later equal values at the same recursion level. This models inclusion groups instead of individual duplicate occurrences.
Common Mistakes: Generating duplicates by choosing subsets in a set; skipping duplicates across recursion depths incorrectly; mutating a reused path after return.
Follow-Up Questions: How could an iterative bit-mask implementation work when n is small? Which implementation is more practical for n above 30?

### P205 - Median of Two Sorted Arrays
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P205_MedianOfTwoSortedArrays.java`
Problem Statement: Given two arrays sorted in ascending order, find their combined median in O(log(min(m,n))) time and O(1) auxiliary space. Null input and two empty arrays return NaN; one empty array is supported. Combined lengths are handled with overflow-safe arithmetic.
Sample Input and Expected Output: `[1,3]`, `[2]` -> `2.0`; `[1,2]`, `[3,4]` -> `2.5`.
Edge Cases: Null or empty arrays; one array empty; repeated values; negative values; very large values; arrays with lengths differing greatly.
Expected Concepts: Binary partition of the shorter array, invariant partition sizes, sentinel guards, overflow-safe midpoint and combined-length arithmetic.
Expected Time / Space Complexity: O(log(min(m,n))) time and O(1) auxiliary space.
Key Answer Points: Partition the shorter array so elements left of the combined partition are no greater than elements right. Search only the shorter array and handle even/odd length using separate left/right maxima and minima.
Common Mistakes: Applying a wrong partition balance for odd totals; overflowing `(low+high)/2`; assuming merging is required.
Follow-Up Questions: How would k-th element selection generalize this partition search? How should the contract represent non-finite or decimal values?

### P211 - Evaluate an Arithmetic Expression with Parentheses
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P211_ArithmeticExpressionParser.java`
Problem Statement: Recursively evaluate a string containing non-negative integer literals, `+`, `-`, `*`, parentheses, and whitespace, returning an exact integer result or an explicit parse/evaluation error.
Sample Input and Expected Output: `"2*(3+(4-1))*2"` -> `24`; `"10-2*3"` -> `4`.
Edge Cases: Null or empty expression; unmatched parentheses; consecutive or trailing operators; division is not supported; integer overflow; unary signs beyond the defined contract.
Expected Concepts: Recursive descent, precedence levels, expression grammar, explicit bounds and overflow handling.
Expected Time / Space Complexity: O(n) time and O(n) stack space in nested input.
Key Answer Points: Separate grammar levels for addition/subtraction, multiplication, and primary expressions. Preserve parse position, reject trailing invalid tokens, and perform overflow checks before arithmetic rather than relying on int wraparound.
Common Mistakes: Using `replace` or ad-hoc substring evaluation; letting operator precedence leak across grammar levels; returning a plausible value for malformed input.
Follow-Up Questions: How would unary minus or division be added without changing precedence? How would a state machine or explicit stack avoid recursion-depth limits?

### P212 - Maximum XOR of Two Array Values
Status: Completed
Java Version: 8
Difficulty / Experience: Advanced (5-8 years)
Company Type: Both
Files: `src/java8/withoutstream/advanced/P212_MaximumXORPair.java`
Problem Statement: Given an array of non-negative integers, return the maximum XOR of any two distinct array positions.
Sample Input and Expected Output: `[3,10,5,25,2,8]` -> `28`.
Edge Cases: Null or empty input; fewer than two values; duplicates; zero; values near `Integer.MAX_VALUE`; negative values outside the contract.
Expected Concepts: Binary trie, greedy most-significant bit construction, prefix masks.
Expected Time / Space Complexity: O(n*b) time and O(n*b) auxiliary space, where b is the bounded integer bit width.
Key Answer Points: Insert each value as a fixed-width binary prefix and search for the opposite bit at each level. The greedy search is equivalent to choosing the highest possible result bit and maintaining a prefix that can achieve it.
Common Mistakes: Requiring two equal array values instead of two valid positions; using a finite bit width smaller than the input domain; applying XOR only to adjacent values.
Follow-Up Questions: How can the maximum XOR for each array prefix be computed? How would a solution change for signed integers?
