package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Core 8 of 9

import java.util.Arrays;

/**
 * =====================================================================================
 * Q148 | LeetCode 518 - Coin Change II   [Medium]
 * Topics: Array, Dynamic Programming, Unbounded Knapsack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 518 - Coin Change II)
 *   https://leetcode.com/problems/coin-change-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array coins representing coins of different denominations and an integer amount representing
 *   a total amount of money.
 *
 *   Return the number of combinations that make up that amount. If that amount of money cannot be made up by any
 *   combination of the coins, return 0.
 *
 *   You may assume that you have an infinite number of each kind of coin.
 *
 *   The final answer is guaranteed to fit into a signed 32-bit integer.
 *
 *   Example 1:
 *
 *   Input: amount = 5, coins = [1,2,5]
 *   Output: 4
 *   Explanation: there are four ways to make up the amount:
 *   5=5
 *   5=2+2+1
 *   5=2+1+1+1
 *   5=1+1+1+1+1
 *
 *   Example 2:
 *
 *   Input: amount = 3, coins = [2]
 *   Output: 0
 *   Explanation: the amount of 3 cannot be made up just with coins of 2.
 *
 *   Example 3:
 *
 *   Input: amount = 10, coins = [10]
 *   Output: 1
 *
 *   Constraints:
 *
 *   - 1 <= coins.length <= 300
 *   - 1 <= coins[i] <= 5000
 *   - All the values of coins are unique.
 *   - 0 <= amount <= 5000
 *
 * PROBLEM
 *   Count the number of COMBINATIONS (order does not matter) of coins (unlimited supply of each) that make up
 *   `amount`.   amount=5, coins=[1,2,5] -> 4 (5; 2+2+1; 2+1+1+1; 1+1+1+1+1)      amount=3, coins=[2] -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- UNBOUNDED KNAPSACK, count of combinations
 *   dp[a] = number of ways to form amount a. The LOOP ORDER decides whether you count combinations or
 *   permutations:
 *       for coin in coins:            <- OUTER loop over coins
 *           for a in coin..amount:    <- inner loop over amounts, INCREASING (a coin may be reused)
 *               dp[a] += dp[a - coin]
 *   Coins outermost = each coin type is "considered once, in order" => each multiset counted ONCE
 *   (combinations). Swapping the loops counts ordered sequences (LC 377 Combination Sum IV).
 *
 * STEP 2: EDGE CASES
 *   - amount = 0 -> 1 (the empty combination) ; no coins and amount > 0 -> 0
 *   - coin larger than the amount ; duplicate coin values (problem says distinct) ; large answers (fits int)
 *   - inner loop direction: INCREASING for unbounded (reuse allowed), DECREASING for 0/1 (Q049)
 */
public class C08_LC0518_CoinChangeII {

    // APPROACH 1: Recursion over (coin index, remaining) - take the coin again, or move to the next coin.
    // Time O(2^(amount/minCoin))   Space O(amount)
    static int recursion(int amount, int[] coins) { return rec(amount, coins, 0); }

    private static int rec(int rem, int[] coins, int i) {
        if (rem == 0) return 1;
        if (rem < 0 || i == coins.length) return 0;
        return rec(rem - coins[i], coins, i) + rec(rem, coins, i + 1);       // use coin i (again) / never use coin i
    }

    // APPROACH 2: Memoised recursion.
    // Time O(amount * n)   Space O(amount * n)
    static int memo(int amount, int[] coins) {
        int[][] m = new int[coins.length + 1][amount + 1];
        for (int[] row : m) Arrays.fill(row, -1);
        return top(amount, coins, 0, m);
    }

    private static int top(int rem, int[] coins, int i, int[][] m) {
        if (rem == 0) return 1;
        if (rem < 0 || i == coins.length) return 0;
        if (m[i][rem] != -1) return m[i][rem];
        return m[i][rem] = top(rem - coins[i], coins, i, m) + top(rem, coins, i + 1, m);
    }

    // APPROACH 3: 2D table dp[i][a] = ways using the first i coins to make a.
    // Time O(amount * n)   Space O(amount * n)
    static int dp2D(int amount, int[] coins) {
        int n = coins.length;
        int[][] dp = new int[n + 1][amount + 1];
        for (int i = 0; i <= n; i++) dp[i][0] = 1;
        for (int i = 1; i <= n; i++)
            for (int a = 1; a <= amount; a++) {
                dp[i][a] = dp[i - 1][a];                                     // never use coin i
                if (a >= coins[i - 1]) dp[i][a] += dp[i][a - coins[i - 1]];  // use it (again)
            }
        return dp[n][amount];
    }

    // APPROACH 4 (OPTIMAL): 1D DP, coins outer, amounts inner INCREASING.
    // Time O(amount * n)   Space O(amount)
    static int dp1D(int amount, int[] coins) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;
        for (int coin : coins)
            for (int a = coin; a <= amount; a++) dp[a] += dp[a - coin];
        return dp[amount];
    }

    /*
     * TIPS & TRICKS
     *  - COMBINATIONS (order irrelevant): coins OUTER, amounts INNER. PERMUTATIONS (order matters, 377): amounts
     *    OUTER, coins INNER. Memorise this - it is a very common interview question.
     *  - Unbounded => inner loop ascending; 0/1 knapsack => descending.
     *  - Count ways -> add; minimum coins (322, Q207) -> min over the same transitions.
     *  - Related: 322 Coin Change, 377, 279 Perfect Squares (Q228), 39 Combination Sum, 416, 494, 1449, 2585.
     */

    public static void main(String[] args) {
        int[] amount = {5, 3, 10, 0, 7, 0, 11, 100, 4};
        int[][] coins = {{1, 2, 5}, {2}, {10}, {}, {2, 3, 5}, {1}, {1, 5, 10}, {1, 5, 10, 25, 50}, {3}};
        int[] e = {4, 0, 1, 1, 2, 1, 4, 292, 0};
        for (int i = 0; i < amount.length; i++) {
            if (amount[i] <= 15) ck("recursion", e[i], recursion(amount[i], coins[i]));
            ck("memo", e[i], memo(amount[i], coins[i]));
            ck("dp2D", e[i], dp2D(amount[i], coins[i]));
            ck("dp1D", e[i], dp1D(amount[i], coins[i]));
        }
        System.out.println("LC 518: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
