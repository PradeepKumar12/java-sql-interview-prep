package java8.withoutstream.advanced;

/**
 * Problem: Find the shortest substring containing each required character
 * with required multiplicity.
 * Approach: Maintain UTF-16 character frequencies in a two-pointer sliding window,
 * moving left only after the window covers every requirement.
 * Time: O(|s|). Space: O(number of distinct UTF-16 characters).
 */
public class P216_MinimumWindowSubstring {
    public static String minimumWindow(String s, String t) {
        if (s == null || t == null) {
            throw new IllegalArgumentException("s and t must not be null");
        }
        if (t.length() == 0) {
            return "";
        }
        if (s.length() == 0 || t.length() > s.length()) {
            return "";
        }

        int[] required = new int[65536];
        int distinct = 0;
        for (int i = 0; i < t.length(); i++) {
            char ch = t.charAt(i);
            if (required[ch] == 0) {
                distinct++;
            }
            required[ch]++;
        }

        int[] present = new int[65536];
        int matched = 0;
        int bestLeft = 0;
        int bestLength = Integer.MAX_VALUE;

        int left = 0;
        for (int right = 0; right < s.length(); right++) {
            char rightChar = s.charAt(right);
            if (required[rightChar] > 0) {
                present[rightChar]++;
                if (present[rightChar] == required[rightChar]) {
                    matched++;
                }
            }

            while (matched == distinct) {
                int windowLength = right - left + 1;
                if (windowLength < bestLength) {
                    bestLeft = left;
                    bestLength = windowLength;
                }

                char leftChar = s.charAt(left);
                if (required[leftChar] > 0) {
                    present[leftChar]--;
                    if (present[leftChar] < required[leftChar]) {
                        matched--;
                    }
                }
                left++;
            }
        }

        return bestLength == Integer.MAX_VALUE
                ? "" : s.substring(bestLeft, bestLeft + bestLength);
    }

    public static void main(String[] args) {
        System.out.println("ADOBECODEBANC / ABC: " +
                minimumWindow("ADOBECODEBANC", "ABC"));
        System.out.println("aab / aa: " + minimumWindow("aab", "aa"));
        System.out.println("Leftmost tie: " +
                minimumWindow("BANCXYZABC", "ABC"));
        System.out.println("No window: " + minimumWindow("xyz", "ABC"));
        System.out.println("Empty t: [" + minimumWindow("abc", "") + "]");

        try {
            minimumWindow(null, "A");
            System.out.println("Null input: FAILED");
        } catch (IllegalArgumentException exception) {
            System.out.println("Null input: PASSED");
        }
    }
}
