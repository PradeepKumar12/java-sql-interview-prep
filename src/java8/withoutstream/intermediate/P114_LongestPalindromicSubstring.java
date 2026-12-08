package java8.withoutstream.intermediate;

/*
 * Problem: Return the leftmost longest palindromic substring.
 * Approach: Expand around every odd and even center and retain only strictly longer matches.
 * Time: O(n^2) time.
 * Space: O(1) auxiliary space.
 */
public class P114_LongestPalindromicSubstring {
    public static String longestPalindromicSubstring(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text must not be null");
        }
        if (text.length() < 2) {
            return text;
        }

        int bestStart = 0;
        int bestLength = 1;
        for (int center = 0; center < text.length(); center++) {
            int[] odd = expand(text, center, center);
            int[] even = expand(text, center, center + 1);
            int[] longest = odd[1] >= even[1] ? odd : even;
            if (longest[1] > bestLength) {
                bestStart = longest[0];
                bestLength = longest[1];
            }
        }
        return text.substring(bestStart, bestStart + bestLength);
    }

    private static int[] expand(String text, int left, int right) {
        while (left >= 0 && right < text.length()
                && text.charAt(left) == text.charAt(right)) {
            left--;
            right++;
        }
        int start = left + 1;
        return new int[]{start, right - left - 1};
    }

    public static void main(String[] args) {
        if (!"bab".equals(longestPalindromicSubstring("babad"))
                && !"aba".equals(longestPalindromicSubstring("babad"))) {
            throw new AssertionError("Leftmost tie handling mismatch");
        }
        if (!"bab".equals(longestPalindromicSubstring("babad"))) {
            throw new AssertionError("babad should return leftmost bab");
        }
        if (!"bb".equals(longestPalindromicSubstring("cbbd"))) {
            throw new AssertionError("cbbd mismatch");
        }
        if (!"".equals(longestPalindromicSubstring(""))
                || !"x".equals(longestPalindromicSubstring("x"))
                || !"aaaa".equals(longestPalindromicSubstring("aaaa"))) {
            throw new AssertionError("Empty, single, or identical case mismatch");
        }
        try {
            longestPalindromicSubstring(null);
            throw new AssertionError("Null text should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }

        System.out.println("babad -> " + longestPalindromicSubstring("babad"));
        System.out.println("cbbd -> " + longestPalindromicSubstring("cbbd"));
        System.out.println("Empty, single, identical, and tie cases passed");
    }
}
