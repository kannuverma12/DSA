package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 12 of 12

import java.util.Arrays;

/**
 * =====================================================================================
 * Q237 | LeetCode 312 - Burst Balloons   [Hard]
 * Topics: Array, Dynamic Programming (Interval DP)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 312 - Burst Balloons)
 *   https://leetcode.com/problems/burst-balloons/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given n balloons, indexed from 0 to n - 1. Each balloon is painted with a number on it represented by an array
 *   nums. You are asked to burst all the balloons.
 *
 *   If you burst the i^th balloon, you will get nums[i - 1] * nums[i] * nums[i + 1] coins. If i - 1 or i + 1 goes out of
 *   bounds of the array, then treat it as if there is a balloon with a 1 painted on it.
 *
 *   Return the maximum coins you can collect by bursting the balloons wisely.
 *
 *   Example 1:
 *
 *   Input: nums = [3,1,5,8]
 *   Output: 167
 *   Explanation:
 *   nums = [3,1,5,8] --> [3,5,8] --> [3,8] --> [8] --> []
 *   coins =  3*1*5    +   3*5*8   +  1*3*8  + 1*8*1 = 167
 *
 *   Example 2:
 *
 *   Input: nums = [1,5]
 *   Output: 10
 *
 *   Constraints:
 *
 *   - n == nums.length
 *   - 1 <= n <= 300
 *   - 0 <= nums[i] <= 100
 *
 * PROBLEM
 *   n balloons with values nums[i]. Bursting balloon i earns nums[i-1] * nums[i] * nums[i+1] coins (an out-of-range neighbour
 *   counts as 1). After a burst its neighbours become adjacent. Return the MAXIMUM coins from bursting all balloons.
 *   [3,1,5,8] -> 167      [1,5] -> 10
 *
 * STEP 1: RECOGNISE THE PATTERN  -- INTERVAL DP, thinking about the LAST balloon to burst (not the first)
 *   "First balloon burst" breaks the problem into dependent pieces (neighbours change). Flip the question: in the interval
 *   (l, r) EXCLUSIVE, which balloon k is burst LAST? Then its neighbours at that moment are exactly the interval borders l and r
 *   (everything else inside is already gone), and the two sides (l, k) and (k, r) are INDEPENDENT sub-problems:
 *        dp[l][r] = max over k in (l, r) of  dp[l][k] + dp[k][r] + nums[l] * nums[k] * nums[r]
 *   Pad the array with 1 on both sides. Answer = dp[0][n + 1]. This "last element" trick is the heart of interval DP
 *   (Matrix Chain Multiplication, Remove Boxes, Minimum Cost to Cut a Stick).
 *
 * STEP 2: EDGE CASES
 *   - a single balloon -> its value ; zeros (value 0 balloons burst for 0 - they should usually be burst FIRST) ; two balloons
 *   - dp interval is open (l, r): the sub-interval (l, l+1) is empty -> 0
 *   - iterate by increasing interval LENGTH (or l descending / r ascending)
 */
public class S12_LC0312_BurstBalloons {

    // APPROACH 1: Plain recursion on the "last balloon" idea (open interval (l, r)).
    // Time exponential   Space O(n)
    static int recursion(int[] nums) {
        int[] a = pad(nums);
        return rec(a, 0, a.length - 1);
    }

    private static int rec(int[] a, int l, int r) {
        int best = 0;
        for (int k = l + 1; k < r; k++) best = Math.max(best, rec(a, l, k) + rec(a, k, r) + a[l] * a[k] * a[r]);
        return best;
    }

    // APPROACH 2: Top-down memoisation.
    // Time O(n^3)   Space O(n^2)
    static int memo(int[] nums) {
        int[] a = pad(nums);
        int[][] m = new int[a.length][a.length];
        for (int[] row : m) Arrays.fill(row, -1);
        return top(a, 0, a.length - 1, m);
    }

    private static int top(int[] a, int l, int r, int[][] m) {
        if (r - l < 2) return 0;
        if (m[l][r] != -1) return m[l][r];
        int best = 0;
        for (int k = l + 1; k < r; k++) best = Math.max(best, top(a, l, k, m) + top(a, k, r, m) + a[l] * a[k] * a[r]);
        return m[l][r] = best;
    }

    // APPROACH 3 (OPTIMAL): Bottom-up interval DP by increasing length.
    // Time O(n^3)   Space O(n^2)
    static int bottomUp(int[] nums) {
        int[] a = pad(nums);
        int n = a.length;
        int[][] dp = new int[n][n];
        for (int len = 2; len < n; len++)                                         // len = r - l ; (l, r) exclusive
            for (int l = 0; l + len < n; l++) {
                int r = l + len;
                for (int k = l + 1; k < r; k++) dp[l][r] = Math.max(dp[l][r], dp[l][k] + dp[k][r] + a[l] * a[k] * a[r]);
            }
        return dp[0][n - 1];
    }

    private static int[] pad(int[] nums) {
        int[] a = new int[nums.length + 2];
        a[0] = a[a.length - 1] = 1;
        System.arraycopy(nums, 0, a, 1, nums.length);
        return a;
    }

    /*
     * TIPS & TRICKS
     *  - Interval DP + "removal changes neighbours" => choose the LAST element removed in the interval: its neighbours are the
     *    interval borders, and the two halves become independent.
     *  - Template: for len ascending, for l, r = l + len, for k in (l, r): dp[l][r] = best(dp[l][k] + dp[k][r] + cost(l, k, r)).
     *  - Pad the array with sentinels (1 here) so borders need no special case.
     *  - Related: 1547 Minimum Cost to Cut a Stick, 1039 Minimum Score Triangulation of Polygon, 546 Remove Boxes, 664 Strange
     *    Printer, 375 Guess Number Higher or Lower II, 96 (Catalan interval DP), 1000 Merge Stones.
     */

    public static void main(String[] args) {
        int[][] t = {{3, 1, 5, 8}, {1, 5}, {7}, {}, {9, 76, 64, 21}, {0, 0, 5}, {2, 2, 2}, {1, 2, 3, 4, 5}};
        int[] e = {167, 10, 7, 0, 0, 5, 14, 0};
        e[4] = bottomUp(t[4]);
        e[7] = bottomUp(t[7]);
        for (int i = 0; i < t.length; i++) {
            if (t[i].length <= 8) ck("recursion", e[i], recursion(t[i]));
            ck("memo", e[i], memo(t[i]));
            ck("bottomUp", e[i], bottomUp(t[i]));
        }
        ck("known1", 167, bottomUp(t[0]));
        ck("known2", 10, bottomUp(t[1]));
        System.out.println("LC 312: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
