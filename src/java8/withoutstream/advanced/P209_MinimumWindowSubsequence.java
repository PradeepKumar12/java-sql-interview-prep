package java8.withoutstream.advanced;

/*
 * Problem: Find the shortest contiguous substring containing a pattern as subsequence.
 * Approach: DP latest start of every pattern prefix ending at each source position.
 *           For an exact pattern match, a candidate is its latest start to current end.
 * Time: O(mn).
 * Space: O(n) plus Unicode code-point arrays.
 */
public class P209_MinimumWindowSubsequence {
    public static String minimumWindowSubsequence(String source, String pattern) {
        if (source == null || pattern == null) {
            return "";
        }
        int[] sourcePoints = source.codePoints().toArray();
        int[] patternPoints = pattern.codePoints().toArray();
        if (patternPoints.length == 0) {
            return "";
        }
        if (sourcePoints.length < patternPoints.length) {
            return "";
        }

        int[] latestStart = new int[patternPoints.length];
        java.util.Arrays.fill(latestStart, -1);
        int bestStart = -1;
        int bestEnd = -1;

        for (int sourceIndex = 0; sourceIndex < sourcePoints.length; sourceIndex++) {
            for (int patternIndex = patternPoints.length - 1; patternIndex >= 0; patternIndex--) {
                if (sourcePoints[sourceIndex] == patternPoints[patternIndex]) {
                    if (patternIndex == 0) {
                        latestStart[0] = sourceIndex;
                    } else if (latestStart[patternIndex - 1] >= 0) {
                        latestStart[patternIndex] = latestStart[patternIndex - 1];
                    }

                    if (patternIndex == patternPoints.length - 1
                            && latestStart[patternIndex] >= 0) {
                        int candidateLength = sourceIndex - latestStart[patternIndex] + 1;
                        int bestLength = bestStart < 0
                                ? Integer.MAX_VALUE : bestEnd - bestStart + 1;
                        if (candidateLength < bestLength
                                || (candidateLength == bestLength
                                        && latestStart[patternIndex] < bestStart)) {
                            bestStart = latestStart[patternIndex];
                            bestEnd = sourceIndex;
                        }
                    }
                }
            }
        }
        return bestStart < 0 ? "" : source.substring(
                source.offsetByCodePoints(0, bestStart),
                source.offsetByCodePoints(0, bestEnd + 1));
    }

    public static void main(String[] args) {
        if (!"bcde".equals(minimumWindowSubsequence("abcdebdde", "bde"))
                || !"".equals(minimumWindowSubsequence("abc", ""))
                || !"".equals(minimumWindowSubsequence(null, "a"))
                || !"".equals(minimumWindowSubsequence("a", "aa"))
                || !"ab".equals(minimumWindowSubsequence("aab", "ab"))
                || !"A😀".equals(minimumWindowSubsequence("XA😀Y", "A😀"))
                || !"".equals(minimumWindowSubsequence("missing", "x"))) {
            throw new AssertionError("Minimum-window validation mismatch");
        }

        System.out.println("Minimum window abcdebdde / bde: "
                + minimumWindowSubsequence("abcdebdde", "bde"));
        System.out.println("Empty, absent, repeated, and Unicode code-point cases passed");
    }
}
