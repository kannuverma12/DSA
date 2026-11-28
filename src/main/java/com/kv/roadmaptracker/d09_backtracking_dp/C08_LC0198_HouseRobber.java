package com.kv.roadmaptracker.d09_backtracking_dp;

// ROADMAP: Day 9 · Backtracking, DP introduction · Core 8 of 8

import java.util.Arrays;

/**
 * =====================================================================================
 * Q084 | LeetCode 198 - House Robber   [Medium]
 * Topics: Array, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 198 - House Robber)
 *   https://leetcode.com/problems/house-robber/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are a professional robber planning to rob houses along a street. Each house has a certain amount of money stashed,
 *   the only constraint stopping you from robbing each of them is that adjacent houses have security systems connected and
 *   it will automatically contact the police if two adjacent houses were broken into on the same night.
 *
 *   Given an integer array nums representing the amount of money of each house, return the maximum amount of money you can
 *   rob tonight without alerting the police.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3,1]
 *   Output: 4
 *   Explanation: Rob house 1 (money = 1) and then rob house 3 (money = 3).
 *   Total amount you can rob = 1 + 3 = 4.
 *
 *   Example 2:
 *
 *   Input: nums = [2,7,9,3,1]
 *   Output: 12
 *   Explanation: Rob house 1 (money = 2), rob house 3 (money = 9) and rob house 5 (money = 1).
 *   Total amount you can rob = 2 + 9 + 1 = 12.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 100
 *   - 0 <= nums[i] <= 400
 *
 * PROBLEM
 *   nums[i] = money in house i. You cannot rob two ADJACENT houses. Maximise the loot.
 *   [1,2,3,1] -> 4 (1 + 3)      [2,7,9,3,1] -> 12 (2 + 9 + 1)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the "take / skip" 1D DP, the foundation of the DP chapter
 *   For house i you choose:
 *       skip it  -> best of the first i-1 houses              dp[i-1]
 *       rob it   -> nums[i] + best of the first i-2 houses    nums[i] + dp[i-2]
 *   dp[i] = max(dp[i-1], nums[i] + dp[i-2]).  Only the last TWO values are ever needed => O(1) space.
 *   Learning ladder: recursion -> memo -> table -> two variables.
 *
 * STEP 2: EDGE CASES
 *   - one house -> nums[0] ; two houses -> max of the two
 *   - zeros ; all equal values ; increasing / decreasing arrays
 *   - do NOT assume "rob every other house" (try [2,1,1,2] -> 4, not 3)
 */
public class C08_LC0198_HouseRobber {

    // APPROACH 1: Plain recursion from the last house.
    // Time O(2^n)   Space O(n)
    static int recursion(int[] a) { return rec(a, a.length - 1); }

    private static int rec(int[] a, int i) {
        if (i < 0) return 0;
        return Math.max(rec(a, i - 1), a[i] + rec(a, i - 2));
    }

    // APPROACH 2: Top-down memoisation.
    // Time O(n)   Space O(n)
    static int memo(int[] a) {
        int[] m = new int[a.length];
        Arrays.fill(m, -1);
        return top(a, a.length - 1, m);
    }

    private static int top(int[] a, int i, int[] m) {
        if (i < 0) return 0;
        if (m[i] != -1) return m[i];
        return m[i] = Math.max(top(a, i - 1, m), a[i] + top(a, i - 2, m));
    }

    // APPROACH 3: Bottom-up array (dp[i + 1] = best for the first i + 1 houses; dp[0] = 0 pads the base).
    // Time O(n)   Space O(n)
    static int dpArray(int[] a) {
        int n = a.length;
        int[] dp = new int[n + 1];
        dp[1] = a[0];
        for (int i = 2; i <= n; i++) dp[i] = Math.max(dp[i - 1], dp[i - 2] + a[i - 1]);
        return dp[n];
    }

    // APPROACH 4 (OPTIMAL): Two rolling variables.
    // Time O(n)   Space O(1)
    static int twoVariables(int[] a) {
        int prev2 = 0, prev1 = 0;                       // best up to i-2 and i-1
        for (int x : a) {
            int cur = Math.max(prev1, prev2 + x);
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }

    /*
     * TIPS & TRICKS
     *  - Choices with an adjacency restriction => dp[i] = max(skip, take + dp[i-2]).
     *  - Recognise "only the last k states matter" => compress to k variables.
     *  - Pad with zeros (dp[0] = 0) to avoid i-2 < 0 branches.
     *  - Variants: 213 House Robber II (circular: max of rob[0..n-2], rob[1..n-1]), 337 on a tree
     *    (return pair {rob, skip}), 740 Delete and Earn (bucket by value), 2560, 256 Paint House.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2, 3, 1}, {2, 7, 9, 3, 1}, {5}, {2, 1}, {2, 1, 1, 2}, {0, 0, 0}, {10, 1, 1, 10, 1, 1, 10}, {1, 3, 1, 3, 100}, {4, 1, 2, 7, 5, 3, 1}};
        int[] e = {4, 12, 5, 2, 4, 0, 30, 103, 14};
        for (int i = 0; i < t.length; i++) {
            ck("recursion", e[i], recursion(t[i]));
            ck("memo", e[i], memo(t[i]));
            ck("dpArray", e[i], dpArray(t[i]));
            ck("twoVariables", e[i], twoVariables(t[i]));
        }
        System.out.println("LC 198: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
