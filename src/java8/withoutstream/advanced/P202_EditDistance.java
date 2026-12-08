package java8.withoutstream.advanced;

/*
 * Problem: Return the minimum insert/delete/replace edit distance.
 * Approach: Use code points and update one rolling DP row, retaining the
 *           previous diagonal before each in-place substitution.
 * Time: O(m*n).
 * Space: O(min(m,n)).
 */
public class P202_EditDistance {
    public static int editDistance(String first, String second) {
        if (first == null || second == null) {
            return -1;
        }

        int firstCodePointCount = first.codePointCount(0, first.length());
        int secondCodePointCount = second.codePointCount(0, second.length());
        String shorter = firstCodePointCount <= secondCodePointCount
                ? first : second;
        String longer = firstCodePointCount <= secondCodePointCount
                ? second : first;
        int shorterCodePointCount = Math.min(firstCodePointCount,
                secondCodePointCount);

        int[] shorterCodePoints = new int[shorterCodePointCount];
        int shorterOffset = 0;
        for (int i = 0; i < shorterCodePointCount; i++) {
            int codePoint = shorter.codePointAt(shorterOffset);
            shorterCodePoints[i] = codePoint;
            shorterOffset += Character.charCount(codePoint);
        }

        int[] row = new int[shorterCodePointCount + 1];
        for (int j = 0; j <= shorterCodePointCount; j++) {
            row[j] = j;
        }

        int longerOffset = 0;
        int longerIndex = 0;
        while (longerOffset < longer.length()) {
            int longerCodePoint = longer.codePointAt(longerOffset);
            int previousDiagonal = row[0];
            row[0] = ++longerIndex;
            for (int j = 1; j <= shorterCodePointCount; j++) {
                int savedDiagonal = row[j];
                int substitution = previousDiagonal
                        + (shorterCodePoints[j - 1] == longerCodePoint ? 0 : 1);
                int insertion = row[j - 1] + 1;
                int deletion = row[j] + 1;
                int smallest = substitution;
                if (insertion < smallest) {
                    smallest = insertion;
                }
                if (deletion < smallest) {
                    smallest = deletion;
                }
                row[j] = smallest;
                previousDiagonal = savedDiagonal;
            }
            longerOffset += Character.charCount(longerCodePoint);
        }
        return row[shorterCodePointCount];
    }

    public static void main(String[] args) {
        if (editDistance("kitten", "sitting") != 3
                || editDistance("", "") != 0
                || editDistance("abc", "") != 3
                || editDistance("same", "same") != 0
                || editDistance("aaaa", "aa") != 2
                || editDistance(null, "a") != -1) {
            throw new AssertionError("Edit-distance validation mismatch");
        }
        // Supplementary characters are compared as full Unicode code points.
        if (editDistance("\uD83D\uDE00", "\uD83D\uDE80") != 1
                || editDistance("\uD83D\uDE00", "\uD83D\uDE00") != 0
                || editDistance("A\uD83D\uDE00B", "A\uD83D\uDE80B") != 1) {
            throw new AssertionError("Unicode code-point validation mismatch");
        }

        StringBuilder longStringBuilder = new StringBuilder(100000);
        for (int i = 0; i < 100000; i++) {
            longStringBuilder.append('a');
        }
        String longString = longStringBuilder.toString();
        if (editDistance("abc", longString) != 99999
                || editDistance(longString, "abc") != 99999) {
            throw new AssertionError("Asymmetric large-string validation mismatch");
        }

        System.out.println("kitten -> sitting: " + editDistance("kitten", "sitting"));
        System.out.println("Empty, identical, repeated, null, supplementary Unicode, and asymmetric large-string cases passed");
    }
}
