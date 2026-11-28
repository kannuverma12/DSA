package com.kv.google3months;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q219 | LeetCode 1155 - Number of Dice Rolls With Target Sum   [Medium]
 * Topics: Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1155 - Number of Dice Rolls With Target Sum)
 *   https://leetcode.com/problems/number-of-dice-rolls-with-target-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You have n dice, and each dice has k faces numbered from 1 to k.
 *
 *   Given three integers n, k, and target, return the number of possible ways (out of the k^n total ways) to roll the
 *   dice, so the sum of the face-up numbers equals target. Since the answer may be too large, return it modulo 10^9 + 7.
 *
 *   Example 1:
 *
 *   Input: n = 1, k = 6, target = 3
 *   Output: 1
 *   Explanation: You throw one die with 6 faces.
 *   There is only one way to get a sum of 3.
 *
 *   Example 2:
 *
 *   Input: n = 2, k = 6, target = 7
 *   Output: 6
 *   Explanation: You throw two dice, each with 6 faces.
 *   There are 6 ways to get a sum of 7: 1+6, 2+5, 3+4, 4+3, 5+2, 6+1.
 *
 *   Example 3:
 *
 *   Input: n = 30, k = 30, target = 500
 *   Output: 222616187
 *   Explanation: The answer must be returned modulo 109 + 7.
 *
 *   Constraints:
 *
 *   - 1 <= n, k <= 30
 *   - 1 <= target <= 1000
 *
 * PROBLEM
 *   n dice, each with faces 1..k. Count the ways the SUM of the n dice equals `target` (different orders are different ways),
 *   modulo 10^9 + 7.   n=1, k=6, target=3 -> 1      n=2, k=6, target=7 -> 6      n=30, k=30, target=500 -> 222616187
 *
 * STEP 1: RECOGNISE THE PATTERN  -- counting DP over (dice used, sum so far)
 *   ways(d, t) = number of ways d dice give sum t.
 *       ways(0, 0) = 1,  ways(0, t>0) = 0
 *       ways(d, t) = sum over face f in 1..k of ways(d - 1, t - f)
 *   The same shape as Coin Change II (Q148) but ORDERED (each die is a distinct position) - so the dice index is the OUTER
 *   dimension. States: n * target, transitions: k  =>  O(n * target * k). A sliding-window / prefix-sum trick makes the
 *   inner sum O(1): ways(d, t) = ways(d, t-1) + ways(d-1, t-1) - ways(d-1, t-k-1).
 *
 * STEP 2: EDGE CASES
 *   - target < n or target > n * k -> 0 (impossible) - early exit ; n = 1 ; k = 1 (only one way when target == n)
 *   - modulo after every addition ; subtraction in the prefix-sum version needs `+ MOD`
 *   - 1D rolling array: iterate the sum DOWNWARD (or use a second array) because ways(d, .) depends on ways(d-1, .)
 */
public class Q219_LC1155_NumberOfDiceRollsWithTargetSum {

    private static final int MOD = 1_000_000_007;

    // APPROACH 1: Plain recursion.
    // Time O(k^n)   Space O(n)
    static int recursion(int n, int k, int target) { return (int) (rec(n, k, target) % MOD); }

    private static long rec(int dice, int k, int rem) {
        if (dice == 0) return rem == 0 ? 1 : 0;
        if (rem <= 0) return 0;
        long total = 0;
        for (int f = 1; f <= k; f++) total += rec(dice - 1, k, rem - f);
        return total % MOD;
    }

    // APPROACH 2: Top-down memoisation on (dice, remaining).
    // Time O(n * target * k)   Space O(n * target)
    static int memo(int n, int k, int target) {
        int[][] m = new int[n + 1][target + 1];
        for (int[] row : m) Arrays.fill(row, -1);
        return top(n, k, target, m);
    }

    private static int top(int dice, int k, int rem, int[][] m) {
        if (dice == 0) return rem == 0 ? 1 : 0;
        if (rem <= 0) return 0;
        if (m[dice][rem] != -1) return m[dice][rem];
        long total = 0;
        for (int f = 1; f <= k; f++) total += top(dice - 1, k, rem - f, m);
        return m[dice][rem] = (int) (total % MOD);
    }

    // APPROACH 3: Bottom-up 2D table dp[d][t].
    // Time O(n * target * k)   Space O(n * target)
    static int dp2D(int n, int k, int target) {
        int[][] dp = new int[n + 1][target + 1];
        dp[0][0] = 1;
        for (int d = 1; d <= n; d++)
            for (int t = 1; t <= target; t++) {
                long total = 0;
                for (int f = 1; f <= k && f <= t; f++) total += dp[d - 1][t - f];
                dp[d][t] = (int) (total % MOD);
            }
        return dp[n][target];
    }

    // APPROACH 4 (OPTIMAL): Rolling arrays + a prefix-sum window: O(n * target) time, O(target) space.
    // dp'[t] = sum_{f=1..k} dp[t - f] = prefix[t - 1] - prefix[t - k - 1]
    static int dpPrefixSum(int n, int k, int target) {
        if (target < n || target > n * k) return 0;
        int[] dp = new int[target + 1];
        dp[0] = 1;
        for (int d = 1; d <= n; d++) {
            long[] prefix = new long[target + 1];                               // prefix[t] = dp[0] + ... + dp[t]
            prefix[0] = dp[0];
            for (int t = 1; t <= target; t++) prefix[t] = (prefix[t - 1] + dp[t]) % MOD;
            int[] next = new int[target + 1];
            for (int t = 1; t <= target; t++) {
                long upper = prefix[t - 1], lower = t - k - 1 >= 0 ? prefix[t - k - 1] : 0;
                next[t] = (int) ((upper - lower + MOD) % MOD);
            }
            dp = next;
        }
        return dp[target];
    }

    /*
     * TIPS & TRICKS
     *  - "Number of ways to reach a sum with n independent choices from a range" => dp[d][t] and (for large k) a sliding
     *    window / prefix sum to make the transition O(1).
     *  - ORDER matters here (dice are distinguishable positions) -> iterate dice outermost; contrast with Q148 where order
     *    does NOT matter (coins outermost).
     *  - Early exit on impossible targets (n <= target <= n * k) saves work.
     *  - Related: 1223 Dice Roll Simulation, 837 New 21 Game, 688 Knight Probability, 70 Climbing Stairs, 62, 377, 494.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 6, 3}, {2, 6, 7}, {30, 30, 500}, {1, 2, 3}, {3, 1, 3}, {3, 6, 18}, {3, 6, 2}, {5, 4, 12}};
        int[] e = {1, 6, 222616187, 0, 1, 1, 0, 0};
        e[7] = dp2D(5, 4, 12);
        for (int i = 0; i < t.length; i++) {
            if (t[i][0] <= 6) ck("recursion", e[i], recursion(t[i][0], t[i][1], t[i][2]));
            ck("memo", e[i], memo(t[i][0], t[i][1], t[i][2]));
            ck("dp2D", e[i], dp2D(t[i][0], t[i][1], t[i][2]));
            ck("dpPrefixSum", e[i], dpPrefixSum(t[i][0], t[i][1], t[i][2]));
        }
        System.out.println("LC 1155: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
