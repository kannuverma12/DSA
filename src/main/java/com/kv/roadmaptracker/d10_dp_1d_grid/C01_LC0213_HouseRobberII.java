package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Core 1 of 9


/**
 * =====================================================================================
 * Q147 | LeetCode 213 - House Robber II   [Medium]
 * Topics: Array, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 213 - House Robber II)
 *   https://leetcode.com/problems/house-robber-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are a professional robber planning to rob houses along a street. Each house has a certain amount of money stashed.
 *   All houses at this place are arranged in a circle. That means the first house is the neighbor of the last one.
 *   Meanwhile, adjacent houses have a security system connected, and it will automatically contact the police if two
 *   adjacent houses were broken into on the same night.
 *
 *   Given an integer array nums representing the amount of money of each house, return the maximum amount of money you can
 *   rob tonight without alerting the police.
 *
 *   Example 1:
 *
 *   Input: nums = [2,3,2]
 *   Output: 3
 *   Explanation: You cannot rob house 1 (money = 2) and then rob house 3 (money = 2), because they are adjacent houses.
 *
 *   Example 2:
 *
 *   Input: nums = [1,2,3,1]
 *   Output: 4
 *   Explanation: Rob house 1 (money = 1) and then rob house 3 (money = 3).
 *   Total amount you can rob = 1 + 3 = 4.
 *
 *   Example 3:
 *
 *   Input: nums = [1,2,3]
 *   Output: 3
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 100
 *   - 0 <= nums[i] <= 1000
 *
 * PROBLEM
 *   Like House Robber (Q084) but the houses are in a CIRCLE: the first and last house are adjacent, so you can
 *   not rob both. [2,3,2] -> 3      [1,2,3,1] -> 4      [1,2,3] -> 3
 *
 * STEP 1: RECOGNISE THE PATTERN  -- break the circle into two LINES
 *   Either the first house is NOT robbed or the last house is NOT robbed (or neither). So
 *       answer = max( robLine(houses 0..n-2), robLine(houses 1..n-1) )
 *   Both sub-problems are the plain linear House Robber. Circular constraint => "try removing one
 *   element of the conflicting pair" - a trick that works for many cyclic DP problems.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> nums[0] (the two ranges would be EMPTY) ; n = 2 -> max of the two
 *   - zeros ; all equal ; the best answer excludes both endpoints
 *   - range helper must accept empty/one-element ranges
 */
public class C01_LC0213_HouseRobberII {

    // APPROACH 1: Recursion with a flag "was the first house robbed?".
    // Time O(2^n)   Space O(n)
    static int recursion(int[] a) {
        if (a.length == 1) return a[0];
        return Math.max(rec(a, 1, false), a[0] + rec(a, 2, true));
    }

    private static int rec(int[] a, int i, boolean firstRobbed) {
        if (i >= a.length) return 0;
        if (i == a.length - 1 && firstRobbed) return 0;                 // last house is adjacent to the robbed first house
        return Math.max(rec(a, i + 1, firstRobbed), a[i] + rec(a, i + 2, firstRobbed));
    }

    // APPROACH 2: Two linear DPs over ranges [0, n-2] and [1, n-1] with a dp array.
    // Time O(n)   Space O(n)
    static int twoLinearDpArray(int[] a) {
        int n = a.length;
        if (n == 1) return a[0];
        return Math.max(robArray(a, 0, n - 2), robArray(a, 1, n - 1));
    }

    private static int robArray(int[] a, int lo, int hi) {
        if (lo > hi) return 0;
        int len = hi - lo + 1;
        int[] dp = new int[len + 2];                                     // dp[i + 2] = best for the first i + 1 houses of the range
        for (int i = 0; i < len; i++) dp[i + 2] = Math.max(dp[i + 1], dp[i] + a[lo + i]);
        return dp[len + 1];
    }

    // APPROACH 3 (OPTIMAL): Two linear passes with rolling variables.
    // Time O(n)   Space O(1)
    static int twoLinearRolling(int[] a) {
        int n = a.length;
        if (n == 1) return a[0];
        return Math.max(robRolling(a, 0, n - 2), robRolling(a, 1, n - 1));
    }

    private static int robRolling(int[] a, int lo, int hi) {
        int prev2 = 0, prev1 = 0;
        for (int i = lo; i <= hi; i++) {
            int cur = Math.max(prev1, prev2 + a[i]);
            prev2 = prev1;
            prev1 = cur;
        }
        return prev1;
    }

    /*
     * TIPS & TRICKS
     *  - Circular array + adjacency restriction => solve TWO linear problems (drop first / drop last) and take
     *    the max. Same split for 918 (circular subarray: total - min), 134 Gas Station, 1388, 2560.
     *  - Handle n == 1 explicitly (both sub-ranges are empty).
     *  - Reuse the helper from House Robber (Q084); the circular version is "just two calls".
     *  - Related: 198, 337 House Robber III (tree), 740 Delete and Earn, 2560 House Robber IV (binary search + greedy),
     *    256 Paint House, 276 Paint Fence.
     */

    public static void main(String[] args) {
        int[][] t = {{2, 3, 2}, {1, 2, 3, 1}, {1, 2, 3}, {5}, {1, 2}, {200, 3, 140, 20, 10}, {0, 0, 0}, {2, 7, 9, 3, 1}, {4, 1, 2, 7, 5, 3, 1}, {1, 1, 1, 2}};
        int[] e = {3, 4, 3, 5, 2, 340, 0, 11, 14, 3};
        for (int i = 0; i < t.length; i++) {
            ck("recursion", e[i], recursion(t[i]));
            ck("twoLinearDpArray", e[i], twoLinearDpArray(t[i]));
            ck("twoLinearRolling", e[i], twoLinearRolling(t[i]));
        }
        System.out.println("LC 213: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
