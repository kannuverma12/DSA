package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q141 | LeetCode 1186 - Maximum Subarray Sum with One Deletion   [Medium]
 * Topics: Array, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1186 - Maximum Subarray Sum with One Deletion)
 *   https://leetcode.com/problems/maximum-subarray-sum-with-one-deletion/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of integers, return the maximum sum for a non-empty subarray (contiguous elements) with at most one
 *   element deletion. In other words, you want to choose a subarray and optionally delete one element from it so that
 *   there is still at least one element left and the sum of the remaining elements is maximum possible.
 *
 *   Note that the subarray needs to be non-empty after deleting one element.
 *
 *   Example 1:
 *
 *   Input: arr = [1,-2,0,3]
 *   Output: 4
 *   Explanation: Because we can choose [1, -2, 0, 3] and drop -2, thus the subarray [1, 0, 3] becomes the maximum value.
 *
 *   Example 2:
 *
 *   Input: arr = [1,-2,-2,3]
 *   Output: 3
 *   Explanation: We just choose [3] and it's the maximum sum.
 *
 *   Example 3:
 *
 *   Input: arr = [-1,-1,-1,-1]
 *   Output: -1
 *   Explanation: The final subarray needs to be non-empty. You can't choose [-1] and delete -1 from it, then get an empty
 *   subarray to make the sum equals to 0.
 *
 *   Constraints:
 *
 *   - 1 <= arr.length <= 10^5
 *   - -10^4 <= arr[i] <= 10^4
 *
 * PROBLEM
 *   Choose a NON-EMPTY subarray and optionally DELETE at most one element from it (the result must stay
 *   non-empty). Return the maximum sum possible.   [1,-2,0,3] -> 4 ([1,0,3])      [1,-2,-2,3] -> 3
 *   [-1,-1,-1,-1] -> -1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Kadane (Q008 / LC 53) with an extra "used the deletion?" state
 *   noDel[i] = best sum of a subarray ENDING at i with NO deletion       = Kadane:  max(a[i], noDel[i-1] + a[i])
 *   oneDel[i] = best sum ending at i that HAS deleted one element:
 *       - delete a[i] itself: the subarray before it, ending at i-1, with no deletion   -> noDel[i-1]
 *       - delete an earlier element: extend a "one deletion" subarray                    -> oneDel[i-1] + a[i]
 *       oneDel[i] = max(noDel[i-1], oneDel[i-1] + a[i])
 *   answer = max over i of max(noDel[i], oneDel[i]).
 *   Equivalent: prefix[i] = best ending at i, suffix[i] = best starting at i, answer joins prefix[i-1] +
 *   suffix[i+1] (skip i).
 *
 * STEP 2: EDGE CASES
 *   - all negative -> the answer is the largest single element (deleting is never useful then; the subarray must
 *     stay non-empty so you can't "delete everything")
 *   - length 1 -> that element ; zeros ; a single huge negative in the middle ([5,-100,5] -> 10)
 *   - first iteration: oneDel[0] has no meaning (needs at least one element left): initialise with -infinity
 *     (use a large negative sentinel that does not overflow when added to)
 */
public class Q141_LC1186_MaximumSubarraySumWithOneDeletion {

    // APPROACH 1: Brute force - every subarray, try deleting each element (or none).
    // Time O(n^3) (O(n^2) with running sums)   Space O(1)
    static int bruteForce(int[] a) {
        int best = Integer.MIN_VALUE, n = a.length;
        for (int i = 0; i < n; i++)
            for (int j = i; j < n; j++) {
                int sum = 0, min = Integer.MAX_VALUE;
                for (int k = i; k <= j; k++) { sum += a[k]; min = Math.min(min, a[k]); }
                best = Math.max(best, sum);                                      // no deletion
                if (j > i) best = Math.max(best, sum - min);                     // delete the smallest (best choice)
            }
        return best;
    }

    // APPROACH 2: Prefix/suffix Kadane arrays; combine around each skipped element.
    // Time O(n)   Space O(n)
    static int prefixSuffix(int[] a) {
        int n = a.length;
        int[] end = new int[n], start = new int[n];
        end[0] = a[0];
        int best = a[0];
        for (int i = 1; i < n; i++) { end[i] = Math.max(a[i], end[i - 1] + a[i]); best = Math.max(best, end[i]); }
        start[n - 1] = a[n - 1];
        for (int i = n - 2; i >= 0; i--) start[i] = Math.max(a[i], start[i + 1] + a[i]);
        for (int i = 1; i < n - 1; i++) best = Math.max(best, end[i - 1] + start[i + 1]);       // delete a[i]
        return best;
    }

    // APPROACH 3 (OPTIMAL): Two-state DP with O(1) space.
    // Time O(n)   Space O(1)
    static int twoStates(int[] a) {
        int noDel = a[0], oneDel = Integer.MIN_VALUE / 2, best = a[0];
        for (int i = 1; i < a.length; i++) {
            oneDel = Math.max(noDel, oneDel + a[i]);            // use the OLD noDel: delete a[i], or extend an earlier deletion
            noDel = Math.max(a[i], noDel + a[i]);
            best = Math.max(best, Math.max(noDel, oneDel));
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Kadane with one allowed exception" => add a state dimension: (0 exceptions used, 1 used). The
     *    transition for the exception state is exactly: take the exception HERE (from state 0 at i-1) or
     *    carry it from before (state 1 at i-1 + a[i]).
     *  - Update the states in the right ORDER (oneDel before noDel, both from the previous noDel).
     *  - Prefix/suffix formulation generalises to "delete one element" in many array problems
     *    (e.g. 238 product except self, 1493, 3738 in this list: Q132).
     *  - Related: 53 Maximum Subarray (Q008), 152 Maximum Product Subarray, 918 Circular, 1749, 1191.
     */

    public static void main(String[] args) {
        int[][] t = {{1, -2, 0, 3}, {1, -2, -2, 3}, {-1, -1, -1, -1}, {5, -100, 5}, {7}, {-5, 1}, {2, 1, -2, -5, -2}, {8, -1, 6, -7, -4, 5, -4, 7, -6}};
        int[] e = {4, 3, -1, 10, 7, 1, 3, 17};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("prefixSuffix", e[i], prefixSuffix(t[i]));
            ck("twoStates", e[i], twoStates(t[i]));
        }
        Random rnd = new Random(6);
        for (int it = 0; it < 3000; it++) {
            int[] a = new int[1 + rnd.nextInt(12)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(21) - 10;
            int b = bruteForce(a);
            ck("random prefixSuffix", b, prefixSuffix(a));
            ck("random twoStates", b, twoStates(a));
        }
        System.out.println("LC 1186: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
