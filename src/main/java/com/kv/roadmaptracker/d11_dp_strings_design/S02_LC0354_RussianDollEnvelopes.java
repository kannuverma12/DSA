package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Stretch 2 of 5

import java.util.Arrays;

/**
 * =====================================================================================
 * Q019 | LeetCode 354 - Russian Doll Envelopes   [Hard]
 * Topics: Array, Binary Search, Dynamic Programming, Sorting (LIS)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 354 - Russian Doll Envelopes)
 *   https://leetcode.com/problems/russian-doll-envelopes/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 2D array of integers envelopes where envelopes[i] = [w_i, h_i] represents the width and the height of
 *   an envelope.
 *
 *   One envelope can fit into another if and only if both the width and height of one envelope are greater than the other
 *   envelope's width and height.
 *
 *   Return the maximum number of envelopes you can Russian doll (i.e., put one inside the other).
 *
 *   Note: You cannot rotate an envelope.
 *
 *   Example 1:
 *
 *   Input: envelopes = [[5,4],[6,4],[6,7],[2,3]]
 *   Output: 3
 *   Explanation: The maximum number of envelopes you can Russian doll is 3 ([2,3] => [5,4] => [6,7]).
 *
 *   Example 2:
 *
 *   Input: envelopes = [[1,1],[1,1],[1,1]]
 *   Output: 1
 *
 *   Constraints:
 *
 *   - 1 <= envelopes.length <= 10^5
 *   - envelopes[i].length == 2
 *   - 1 <= w_i, h_i <= 10^5
 *
 * PROBLEM
 *   envelopes[i] = [w, h]. One fits inside another only if BOTH w and h are STRICTLY smaller.
 *   Return the longest nesting chain (no rotation).
 *   [[5,4],[6,4],[6,7],[2,3]] -> 3  ([2,3] => [5,4] => [6,7])
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "2D -> 1D LIS"
 *   Sort by width ASC, then we need a strictly increasing subsequence of heights = LIS.
 *   THE TRAP: equal widths must not chain. Sort ties by height DESCENDING so two envelopes with
 *   the same width can never both be in a strictly increasing height subsequence.
 *
 * STEP 2: EDGE CASES
 *   - identical envelopes -> 1 ; same width different heights -> 1
 *   - single envelope; already sorted / reverse sorted
 *   - n up to 1e5 -> O(n^2) LIS TLEs; need O(n log n) patience sorting
 */
public class S02_LC0354_RussianDollEnvelopes {

    // APPROACH 1: Sort, then O(n^2) LIS DP checking both dimensions.
    // Time O(n^2)   Space O(n)
    static int dpQuadratic(int[][] e) {
        if (e.length == 0) return 0;
        int[][] s = e.clone();
        Arrays.sort(s, (x, y) -> x[0] != y[0] ? x[0] - y[0] : x[1] - y[1]);
        int[] dp = new int[s.length];
        int best = 1;
        for (int i = 0; i < s.length; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++)
                if (s[j][0] < s[i][0] && s[j][1] < s[i][1]) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL): Sort (w asc, h desc) + LIS on heights via binary search (patience).
    // tails[len-1] = smallest possible tail of an increasing subsequence of length len.
    // Time O(n log n)   Space O(n)
    static int lisBinarySearch(int[][] e) {
        int[][] s = e.clone();
        Arrays.sort(s, (x, y) -> x[0] != y[0] ? x[0] - y[0] : y[1] - x[1]);
        int[] tails = new int[s.length];
        int size = 0;
        for (int[] env : s) {
            int h = env[1], lo = 0, hi = size;
            while (lo < hi) {                          // first index with tails[idx] >= h (strict LIS)
                int mid = lo + (hi - lo) / 2;
                if (tails[mid] < h) lo = mid + 1; else hi = mid;
            }
            tails[lo] = h;
            if (lo == size) size++;
        }
        return size;
    }

    /*
     * TIPS & TRICKS
     *  - Two-dimensional dominance chain => SORT one dimension, LIS the other.
     *  - Tie-break: same key in sorted dimension -> order the other dimension OPPOSITE.
     *  - LIS template: strict -> lower_bound on tails; non-decreasing -> upper_bound.
     *  - Related: 300 LIS, 673 Number of LIS, 1048 Longest String Chain, 646 Pair Chain,
     *    1691 Stacking Cuboids, 368 Largest Divisible Subset.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{5, 4}, {6, 4}, {6, 7}, {2, 3}}, {{1, 1}, {1, 1}, {1, 1}}, {{1, 3}, {3, 5}, {6, 7}, {6, 8}, {8, 4}, {9, 5}},
            {{4, 5}, {4, 6}, {6, 7}, {2, 3}, {1, 1}}, {{1, 2}, {1, 3}, {1, 4}},
            {{2, 100}, {3, 200}, {4, 300}, {5, 500}, {5, 400}, {5, 250}, {6, 370}, {6, 360}, {7, 380}}
        };
        int[] e = {3, 1, 3, 4, 1, 5};
        for (int i = 0; i < t.length; i++) {
            ck("dpQuadratic", e[i], dpQuadratic(t[i]));
            ck("lisBinarySearch", e[i], lisBinarySearch(t[i]));
        }
        System.out.println("LC 354: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
