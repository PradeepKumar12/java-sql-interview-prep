package java8.withoutstream.basic;

/*
 * Problem: Return the minimum coin count for an amount, or -1 if unreachable.
 * Amounts below zero, Integer.MAX_VALUE, and non-positive denominations are
 * rejected with IllegalArgumentException. Null or empty denominations yield
 * zero for amount zero and -1 for a positive amount.
 * Approach: Build bottom-up dp[a] from smaller amounts using unbounded coin reuse.
 * Time: O(amount * denominations.length) time.
 * Space: O(amount) for the dp table.
 */
public class P019_MinimumCoinChange {

    public static int minimumCoins(int[] coins, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        // amount + 1 would overflow for MAX_VALUE; reject before any allocation.
        if (amount == Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Amount is too large to process");
        }
        if (coins == null) {
            return amount == 0 ? 0 : -1;
        }

        for (int coin : coins) {
            if (coin <= 0) {
                throw new IllegalArgumentException("Coin denominations must be positive");
            }
        }
        if (amount == 0) {
            return 0;
        }
        if (coins.length == 0) {
            return -1;
        }

        int[] dp = new int[amount + 1];
        java.util.Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;

        for (int value = 1; value <= amount; value++) {
            for (int coin : coins) {
                if (coin <= value && dp[value - coin] != Integer.MAX_VALUE) {
                    dp[value] = Math.min(dp[value], dp[value - coin] + 1);
                }
            }
        }
        return dp[amount] == Integer.MAX_VALUE ? -1 : dp[amount];
    }

    private static void verify(int actual, int expected) {
        if (actual != expected) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }

    private static void verifyInvalid(Runnable operation) {
        try {
            operation.run();
            throw new AssertionError("Invalid input should be rejected");
        } catch (IllegalArgumentException expected) {
            // Invalid amounts and denominations are rejected explicitly.
        }
    }

    public static void main(String[] args) {
        verify(minimumCoins(new int[] {1, 3, 4}, 6), 2);
        verify(minimumCoins(new int[] {2}, 3), -1);
        verify(minimumCoins(new int[] {}, 5), -1);
        verify(minimumCoins(null, 5), -1);
        verify(minimumCoins(new int[] {1, 1, 2}, 3), 2);
        verify(minimumCoins(new int[] {1, 2, 5}, 0), 0);
        verify(minimumCoins(null, 0), 0);
        verifyInvalid(new Runnable() {
            public void run() {
                minimumCoins(new int[] {1, 0, 4}, 6);
            }
        });
        verifyInvalid(new Runnable() {
            public void run() {
                minimumCoins(new int[] {1, 2}, -1);
            }
        });
        verifyInvalid(new Runnable() {
            public void run() {
                minimumCoins(new int[] {0}, 0);
            }
        });
        verifyInvalid(new Runnable() {
            public void run() {
                minimumCoins(new int[] {1}, Integer.MAX_VALUE);
            }
        });

        System.out.println("Minimum coins for [1,3,4], amount=6: " +
                minimumCoins(new int[] {1, 3, 4}, 6));
        System.out.println("Edge cases: zero, unreachable, empty/null, duplicate, invalid denomination, negative and maximum amount passed");
    }
}
