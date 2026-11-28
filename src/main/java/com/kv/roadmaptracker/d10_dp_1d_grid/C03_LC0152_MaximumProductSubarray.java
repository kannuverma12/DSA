package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Core 3 of 9

import java.util.Random;

/**
 * =====================================================================================
 * Q194 | LeetCode 152 - Maximum Product Subarray   [Medium]
 * Topics: Array, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 152 - Maximum Product Subarray)
 *   https://leetcode.com/problems/maximum-product-subarray/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums, find a subarray that has the largest product, and return the product.
 *
 *   The test cases are generated so that the answer will fit in a 32-bit integer.
 *
 *   Note that the product of an array with a single element is the value of that element.
 *
 *   ​​​​​​​Example 1:
 *
 *   Input: nums = [2,3,-2,4]
 *   Output: 6
 *   Explanation: [2,3] has the largest product 6.
 *
 *   Example 2:
 *
 *   Input: nums = [-2,0,-1]
 *   Output: 0
 *   Explanation: The result cannot be 2, because [-2,-1] is not a subarray.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 2 * 10^4
 *   - -10 <= nums[i] <= 10
 *   - The product of any subarray of nums is guaranteed to fit in a 32-bit integer.
 *
 * PROBLEM
 *   Find the contiguous non-empty subarray with the LARGEST PRODUCT and return the product.
 *   [2,3,-2,4] -> 6      [-2,0,-1] -> 0      [-2,3,-4] -> 24
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Kadane (Q008) where a NEGATIVE can flip min and max
 *   For sums, the best subarray ending at i is max(x, prev + x). For products a very NEGATIVE running product can
 *   become the best one after multiplying by another negative. So keep BOTH:
 *        maxEnd = max(x, maxEnd * x, minEnd * x)       minEnd = min(x, maxEnd * x, minEnd * x)
 *   (compute both from the OLD values). A zero resets both to 0/x automatically through the `x` option.
 *   Equivalent view: the answer is the best PREFIX product or the best SUFFIX product of each zero-delimited segment
 *   (a prefix scan and a suffix scan, resetting the running product after a zero).
 *
 * STEP 2: EDGE CASES
 *   - single negative element -> that element ; [0] ; zeros splitting the array ; many negatives (even/odd count)
 *   - overflow: guaranteed to fit in 32 bits for the final answer ; intermediate max/min stay within range
 *   - initialise result with nums[0], NOT 0 (the answer may be negative)
 */
public class C03_LC0152_MaximumProductSubarray {

    // APPROACH 1: Brute force - every subarray with a running product.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a) {
        int best = Integer.MIN_VALUE;
        for (int i = 0; i < a.length; i++) {
            long p = 1;
            for (int j = i; j < a.length; j++) { p *= a[j]; best = (int) Math.max(best, p); }
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL): Track the maximum AND minimum product ending at each position.
    // Time O(n)   Space O(1)
    static int maxMinDp(int[] a) {
        int maxEnd = a[0], minEnd = a[0], best = a[0];
        for (int i = 1; i < a.length; i++) {
            int x = a[i], hi = maxEnd * x, lo = minEnd * x;
            maxEnd = Math.max(x, Math.max(hi, lo));
            minEnd = Math.min(x, Math.min(hi, lo));
            best = Math.max(best, maxEnd);
        }
        return best;
    }

    // APPROACH 3: Prefix scan + suffix scan (each resets after a zero). The best product is always a prefix or a suffix
    // of some zero-free segment (with an odd count of negatives, drop everything up to the first/last negative).
    // Time O(n)   Space O(1)
    static int prefixSuffix(int[] a) {
        int n = a.length, best = a[0], pre = 1, suf = 1;
        for (int i = 0; i < n; i++) {
            pre = (pre == 0 ? 1 : pre) * a[i];                       // restart after a zero
            suf = (suf == 0 ? 1 : suf) * a[n - 1 - i];
            best = Math.max(best, Math.max(pre, suf));
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - Product problems: negatives flip order => track BOTH the max and the min ending here (like Kadane with two
     *    states). Update both from the OLD pair (use temporaries).
     *  - Zero acts as a reset; the `x` alone option in max/min covers it.
     *  - Prefix/suffix trick: with an odd number of negatives the optimum drops a prefix or a suffix up to a negative.
     *  - Related: Q008 53, Q141 1186, Q189 918, 238 (Q185), 713 (Q054), 1567 Maximum Length of Subarray With Positive
     *    Product (Q254), 1749.
     */

    public static void main(String[] args) {
        int[][] t = {{2, 3, -2, 4}, {-2, 0, -1}, {-2, 3, -4}, {0, 2}, {-2}, {0}, {-3, -1, -1}, {2, -5, -2, -4, 3}, {1, 2, 3}, {-1, -2, -3, 0, 5}, {3, -1, 4}};
        int[] e = {6, 0, 24, 2, -2, 0, 3, 24, 6, 6, 4};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("maxMinDp", e[i], maxMinDp(t[i]));
            ck("prefixSuffix", e[i], prefixSuffix(t[i]));
        }
        Random rnd = new Random(22);
        for (int it = 0; it < 5000; it++) {
            int[] a = new int[1 + rnd.nextInt(10)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(7) - 3;
            int b = bruteForce(a);
            ck("random dp", b, maxMinDp(a));
            ck("random prefixSuffix", b, prefixSuffix(a));
        }
        System.out.println("LC 152: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
