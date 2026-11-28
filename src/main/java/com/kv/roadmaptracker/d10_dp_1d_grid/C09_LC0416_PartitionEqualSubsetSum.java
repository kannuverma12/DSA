package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Core 9 of 9

import java.math.BigInteger;
import java.util.Arrays;

/**
 * =====================================================================================
 * Q049 | LeetCode 416 - Partition Equal Subset Sum   [Medium]
 * Topics: Array, Dynamic Programming, 0/1 Knapsack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 416 - Partition Equal Subset Sum)
 *   https://leetcode.com/problems/partition-equal-subset-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums, return true if you can partition the array into two subsets such that the sum of the
 *   elements in both subsets is equal or false otherwise.
 *
 *   Example 1:
 *
 *   Input: nums = [1,5,11,5]
 *   Output: true
 *   Explanation: The array can be partitioned as [1, 5, 5] and [11].
 *
 *   Example 2:
 *
 *   Input: nums = [1,2,3,5]
 *   Output: false
 *   Explanation: The array cannot be partitioned into equal sum subsets.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 200
 *   - 1 <= nums[i] <= 100
 *
 * PROBLEM
 *   Can the array be split into two subsets with EQUAL sum?   [1,5,11,5] -> true ([1,5,5] | [11])
 *
 * STEP 1: RECOGNISE THE PATTERN  -- 0/1 KNAPSACK / SUBSET SUM
 *   Equal halves <=> there is a subset with sum = total / 2. So:
 *     - total odd -> false immediately
 *     - otherwise: "is there a subset summing to target = total/2?"  -> SUBSET-SUM DP
 *   State: dp[i][s] = can the first i numbers form sum s?
 *          dp[i][s] = dp[i-1][s]  OR  dp[i-1][s - a[i]]       (skip / take)
 *   Compress to 1D by iterating s DOWNWARD (each item used at most once).
 *
 * STEP 2: EDGE CASES
 *   - odd total ; single element ; one element larger than target -> false
 *   - zeros ; all equal elements ; many items (<=200) with sum <= 20000
 *   - 1D DP must loop sums in DECREASING order, otherwise an item is reused (unbounded knapsack)
 */
public class C09_LC0416_PartitionEqualSubsetSum {

    // APPROACH 1: Plain recursion (take / skip) - exponential.
    // Time O(2^n)   Space O(n)
    static boolean recursion(int[] a) {
        int total = Arrays.stream(a).sum();
        return total % 2 == 0 && rec(a, 0, total / 2);
    }

    private static boolean rec(int[] a, int i, int rem) {
        if (rem == 0) return true;
        if (i == a.length || rem < 0) return false;
        return rec(a, i + 1, rem - a[i]) || rec(a, i + 1, rem);
    }

    // APPROACH 2: Memoised recursion over (index, remaining).
    // Time O(n * target)   Space O(n * target)
    static boolean memo(int[] a) {
        int total = Arrays.stream(a).sum();
        if (total % 2 != 0) return false;
        int target = total / 2;
        Boolean[][] m = new Boolean[a.length + 1][target + 1];
        return solve(a, 0, target, m);
    }

    private static boolean solve(int[] a, int i, int rem, Boolean[][] m) {
        if (rem == 0) return true;
        if (i == a.length || rem < 0) return false;
        if (m[i][rem] != null) return m[i][rem];
        return m[i][rem] = solve(a, i + 1, rem - a[i], m) || solve(a, i + 1, rem, m);
    }

    // APPROACH 3: Bottom-up 2D DP table.
    // Time O(n * target)   Space O(n * target)
    static boolean dp2D(int[] a) {
        int total = Arrays.stream(a).sum();
        if (total % 2 != 0) return false;
        int target = total / 2, n = a.length;
        boolean[][] dp = new boolean[n + 1][target + 1];
        dp[0][0] = true;
        for (int i = 1; i <= n; i++)
            for (int s = 0; s <= target; s++)
                dp[i][s] = dp[i - 1][s] || (s >= a[i - 1] && dp[i - 1][s - a[i - 1]]);
        return dp[n][target];
    }

    // APPROACH 4 (OPTIMAL space): 1D DP, iterate sums DOWNWARD.
    // Time O(n * target)   Space O(target)
    static boolean dp1D(int[] a) {
        int total = Arrays.stream(a).sum();
        if (total % 2 != 0) return false;
        int target = total / 2;
        boolean[] dp = new boolean[target + 1];
        dp[0] = true;
        for (int x : a)
            for (int s = target; s >= x; s--) dp[s] |= dp[s - x];
        return dp[target];
    }

    // APPROACH 5: Bitset DP - bit s of `bits` = "sum s is reachable"; adding x == shift left by x.
    // Time O(n * target / 64)   Space O(target / 64)
    static boolean bitset(int[] a) {
        int total = Arrays.stream(a).sum();
        if (total % 2 != 0) return false;
        BigInteger bits = BigInteger.ONE;
        for (int x : a) bits = bits.or(bits.shiftLeft(x));
        return bits.testBit(total / 2);
    }

    /*
     * TIPS & TRICKS
     *  - "Split into two equal-sum groups" / "subset with sum S" => 0/1 knapsack on reachability.
     *  - 0/1 knapsack 1D: inner loop DECREASING. Unbounded knapsack (518, 322, 279): inner loop INCREASING.
     *  - The bitset one-liner (`bits |= bits << x`) is a favourite in contests.
     *  - Related: 494 Target Sum, 698 Partition to K Equal Sum Subsets, 1049 Last Stone Weight II,
     *    2035 (this list: meet in the middle), 474 Ones and Zeroes, 322, 518.
     */

    public static void main(String[] args) {
        int[][] a = {{1, 5, 11, 5}, {1, 2, 3, 5}, {1, 1}, {2}, {100, 100, 100, 100}, {1, 2, 5}, {3, 3, 3, 4, 5}, {0, 0}, {14, 9, 8, 4, 3, 2}};
        boolean[] e = {true, false, true, false, true, false, true, true, true};
        for (int i = 0; i < a.length; i++) {
            ck("recursion", e[i], recursion(a[i]));
            ck("memo", e[i], memo(a[i]));
            ck("dp2D", e[i], dp2D(a[i]));
            ck("dp1D", e[i], dp1D(a[i]));
            ck("bitset", e[i], bitset(a[i]));
        }
        System.out.println("LC 416: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
