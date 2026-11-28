package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q171 | LeetCode 3904 - Smallest Stable Index II   [Medium]
 * Topics: Array, Prefix / Suffix precomputation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3904 - Smallest Stable Index II)
 *   https://leetcode.com/problems/smallest-stable-index-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array nums of length n and an integer k.
 *
 *   For each index i, define its instability score as max(nums[0..i]) - min(nums[i..n - 1]).
 *
 *   In other words:
 *
 *   - max(nums[0..i]) is the largest value among the elements from index 0 to index i.
 *   - min(nums[i..n - 1]) is the smallest value among the elements from index i to index n - 1.
 *
 *   An index i is called stable if its instability score is less than or equal to k.
 *
 *   Return the smallest stable index. If no such index exists, return -1.
 *
 *   Example 1:
 *
 *   Input: nums = [5,0,1,4], k = 3
 *
 *   Output: 3
 *
 *   Explanation:
 *
 *   - At index 0: The maximum in [5] is 5, and the minimum in [5, 0, 1, 4] is 0, so the instability score is 5 - 0 = 5.
 *   - At index 1: The maximum in [5, 0] is 5, and the minimum in [0, 1, 4] is 0, so the instability score is 5 - 0 = 5.
 *   - At index 2: The maximum in [5, 0, 1] is 5, and the minimum in [1, 4] is 1, so the instability score is 5 - 1 = 4.
 *   - At index 3: The maximum in [5, 0, 1, 4] is 5, and the minimum in [4] is 4, so the instability score is 5 - 4 = 1.
 *   - This is the first index with an instability score less than or equal to k = 3. Thus, the answer is 3.
 *
 *   Example 2:
 *
 *   Input: nums = [3,2,1], k = 1
 *
 *   Output: -1
 *
 *   Explanation:
 *
 *   - At index 0, the instability score is 3 - 1 = 2.
 *   - At index 1, the instability score is 3 - 1 = 2.
 *   - At index 2, the instability score is 3 - 1 = 2.
 *   - None of these values is less than or equal to k = 1, so the answer is -1.
 *
 *   Example 3:
 *
 *   Input: nums = [0], k = 0
 *
 *   Output: 0
 *
 *   Explanation:
 *
 *   At index 0, the instability score is 0 - 0 = 0, which is less than or equal to k = 0. Therefore, the answer is 0.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - 0 <= nums[i] <= 10^9
 *   - 0 <= k <= 10^9
 *
 * PROBLEM
 *   The instability of index i is max(nums[0..i]) - min(nums[i..n-1]). Index i is STABLE if instability <= k. Return the smallest stable
 *   index, or -1.   [5,0,1,4], k=3 -> 3      [3,2,1], k=1 -> -1      [0], k=0 -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- prefix aggregate on one side, suffix aggregate on the other
 *   The score combines a PREFIX maximum with a SUFFIX minimum. Compute the suffix minimum array once (right to left), then sweep left to
 *   right keeping the running prefix maximum, and return the first i with prefMax - sufMin[i] <= k. O(n) time, O(n) space (the "II" version
 *   has n up to 10^5, so the O(n^2) rescan of the easy version times out).
 *   Variation: keep BOTH arrays (clearer) or only the suffix array (less memory).
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> instability 0 ; k = 0 requires prefix max == suffix min (a "partition point")
 *   - note index i is in BOTH ranges (nums[i] is part of the prefix max and the suffix min), so the score is never negative
 *   - values up to 10^9: differences fit in int, but use long when in doubt
 */
public class Q171_LC3904_SmallestStableIndexII {

    // APPROACH 1: Brute force - recompute the prefix max and suffix min for every index.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a, int k) {
        int n = a.length;
        for (int i = 0; i < n; i++) {
            int mx = Integer.MIN_VALUE, mn = Integer.MAX_VALUE;
            for (int j = 0; j <= i; j++) mx = Math.max(mx, a[j]);
            for (int j = i; j < n; j++) mn = Math.min(mn, a[j]);
            if ((long) mx - mn <= k) return i;
        }
        return -1;
    }

    // APPROACH 2: Two precomputed arrays (prefix max and suffix min).
    // Time O(n)   Space O(n)
    static int twoArrays(int[] a, int k) {
        int n = a.length;
        int[] pre = new int[n], suf = new int[n];
        pre[0] = a[0];
        for (int i = 1; i < n; i++) pre[i] = Math.max(pre[i - 1], a[i]);
        suf[n - 1] = a[n - 1];
        for (int i = n - 2; i >= 0; i--) suf[i] = Math.min(suf[i + 1], a[i]);
        for (int i = 0; i < n; i++) if ((long) pre[i] - suf[i] <= k) return i;
        return -1;
    }

    // APPROACH 3 (OPTIMAL space): suffix-min array + a running prefix maximum, stop at the first stable index.
    // Time O(n)   Space O(n) (one array)
    static int suffixPlusRunningMax(int[] a, int k) {
        int n = a.length;
        int[] suf = new int[n];
        suf[n - 1] = a[n - 1];
        for (int i = n - 2; i >= 0; i--) suf[i] = Math.min(suf[i + 1], a[i]);
        int mx = Integer.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            mx = Math.max(mx, a[i]);
            if ((long) mx - suf[i] <= k) return i;
        }
        return -1;
    }

    /*
     * TIPS & TRICKS
     *  - "f(prefix) combined with g(suffix) at every index" => precompute the suffix side, stream the prefix side. Same skeleton as
     *    238 Product of Array Except Self, 42 Trapping Rain Water (prefix max / suffix max), 768 Max Chunks To Make Sorted II.
     *  - A candidate "split" is stable when the prefix max <= suffix min (k = 0): this is exactly the chunk-boundary test of 768.
     *  - Because the smallest index is wanted, return on the first hit while sweeping left to right.
     *  - Related: 42, 238, 768, 769, 2219 Maximum Sum Score of Array.
     */

    public static void main(String[] args) {
        int[][] t = {{5, 0, 1, 4}, {3, 2, 1}, {0}, {1, 2, 3, 4}, {4, 3, 2, 1}, {2, 2, 2}};
        int[] k = {3, 1, 0, 0, 3, 0};
        int[] e = {3, -1, 0, 0, 0, 0};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce " + i, e[i], bruteForce(t[i], k[i]));
            ck("twoArrays " + i, e[i], twoArrays(t[i], k[i]));
            ck("suffixPlusRunningMax " + i, e[i], suffixPlusRunningMax(t[i], k[i]));
        }
        Random rnd = new Random(171);
        for (int it = 0; it < 10000; it++) {
            int[] a = new int[1 + rnd.nextInt(12)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(15);
            int kk = rnd.nextInt(8), b = bruteForce(a, kk);
            ck("random 2", b, twoArrays(a, kk));
            ck("random 3", b, suffixPlusRunningMax(a, kk));
        }
        System.out.println("LC 3904: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
