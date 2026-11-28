package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Core 4 of 7

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 300 - Longest Increasing Subsequence   [Medium]
 * Topics: Array, Binary Search, Dynamic Programming
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/longest-increasing-subsequence/)
 *   Given an integer array, return the length of the longest STRICTLY increasing subsequence
 *   (elements keep their order, gaps allowed).
 *     [10,9,2,5,3,7,101,18] -> 4  ([2,3,7,101])     [0,1,0,3,2,3] -> 4     [7,7,7,7] -> 1
 *   Constraints: 1 <= n <= 2500. Follow-up: O(n log n).
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "dp that must END at i", then the patience trick
 *   O(n^2): dp[i] = longest increasing subsequence ending exactly at i
 *           = 1 + max(dp[j]) over j < i with a[j] < a[i].  Answer = max over all i.
 *   O(n log n): tails[k] = smallest possible last value of an increasing subsequence of length k+1.
 *           tails is sorted, so for each x binary-search the first tail >= x and overwrite it
 *           (or append). A smaller tail is never worse: it leaves more room to extend.
 *
 * EDGE CASES
 *   - all equal -> 1 (strict increase); use lower bound (>= x) for strict, upper bound (> x) for non-decreasing
 *   - tails is NOT the actual subsequence; keep parent pointers if you must print it
 *
 * TIPS
 *   - Applications: Russian Doll Envelopes (LC 354: sort w asc, h DESC, then LIS on h),
 *     Longest String Chain (LC 1048), number of LIS (LC 673: also count ways).
 */
public class C04_LC0300_LongestIncreasingSubsequence {

    /** Approach 1 - try every subsequence (take/skip). Time O(2^n), Space O(n). Tiny n only. */
    static int bruteForce(int[] a) { return go(a, 0, Long.MIN_VALUE); }
    private static int go(int[] a, int i, long last) {
        if (i == a.length) return 0;
        int skip = go(a, i + 1, last);
        int take = a[i] > last ? 1 + go(a, i + 1, a[i]) : 0;
        return Math.max(skip, take);
    }

    /** Approach 2 - O(n^2) DP ending at i. Space O(n). */
    static int quadratic(int[] a) {
        int[] dp = new int[a.length];
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++) if (a[j] < a[i]) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    /** Approach 3 - tails + binary search (optimal). Time O(n log n), Space O(n). */
    static int tails(int[] a) {
        int[] t = new int[a.length];
        int len = 0;
        for (int x : a) {
            int lo = 0, hi = len;                          // first tail >= x
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (t[mid] >= x) hi = mid; else lo = mid + 1; }
            t[lo] = x;
            if (lo == len) len++;
        }
        return len;
    }

    public static void main(String[] args) {
        check(new int[]{10, 9, 2, 5, 3, 7, 101, 18}, 4);
        check(new int[]{0, 1, 0, 3, 2, 3}, 4);
        check(new int[]{7, 7, 7, 7}, 1);
        Random rnd = new Random(12);
        for (int k = 0; k < 2000; k++) {
            int[] a = new int[1 + rnd.nextInt(12)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(10);
            check(a, bruteForce(a));
        }
        System.out.println("LC 300: all approaches passed");
    }

    private static void check(int[] a, int exp) {
        if (bruteForce(a) != exp || quadratic(a) != exp || tails(a) != exp)
            throw new AssertionError(Arrays.toString(a) + " expected " + exp);
    }
}
