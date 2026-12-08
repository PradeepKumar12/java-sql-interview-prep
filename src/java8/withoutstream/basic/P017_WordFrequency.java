package java8.withoutstream.basic;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Problem: Count word frequencies in a list of text tokens.
 * Approach: Trim each element, split whitespace, and update a linked hash map in first-seen order.
 * Time: O(n) expected time, where n is the number of resulting tokens.
 * Space: O(u) for u distinct words.
 */
public class P017_WordFrequency {

    public static Map<String, Integer> countWordFrequencies(List<String> input) {
        Map<String, Integer> frequencies = new LinkedHashMap<String, Integer>();
        if (input == null) {
            return frequencies;
        }

        for (String element : input) {
            if (element == null) {
                continue;
            }
            String trimmed = element.trim();
            if (trimmed.length() == 0) {
                continue;
            }
            String[] words = trimmed.split("\\s+");
            for (String word : words) {
                Integer count = frequencies.get(word);
                frequencies.put(word, count == null ? 1 : count + 1);
            }
        }
        return frequencies;
    }

    private static void verify(Map<String, Integer> actual, String word, int expected) {
        Integer count = actual.get(word);
        if (count == null || count.intValue() != expected) {
            throw new AssertionError("Expected " + word + "=" + expected + " but got " + count);
        }
    }

    public static void main(String[] args) {
        Map<String, Integer> result =
                countWordFrequencies(java.util.Arrays.asList("Java", " SQL ", "Java", null, "Java", ""));
        verify(result, "Java", 3);
        verify(result, "SQL", 1);
        if (result.size() != 2) {
            throw new AssertionError("Unexpected distinct-word count: " + result);
        }
        if (!countWordFrequencies(null).isEmpty() || !countWordFrequencies(java.util.Collections.<String>emptyList()).isEmpty()) {
            throw new AssertionError("Empty/null input should return an empty map");
        }

        System.out.println("Word frequencies: " + result);
        System.out.println("Edge cases: null list/element, empty strings, whitespace, repeats passed");
    }
}
