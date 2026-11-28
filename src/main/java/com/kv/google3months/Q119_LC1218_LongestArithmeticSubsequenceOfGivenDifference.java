package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q119 | LeetCode 1218 - Longest Arithmetic Subsequence of Given Difference   [Medium]
 * Topics: Array, Hash Table, Dynamic Programming
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1218 - Longest Arithmetic Subsequence of Given Difference)
 *   https://leetcode.com/problems/longest-arithmetic-subsequence-of-given-difference/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array arr and an integer difference, return the length of the longest subsequence in arr which is an
 *   arithmetic sequence such that the difference between adjacent elements in the subsequence equals difference.
 *
 *   A subsequence is a sequence that can be derived from arr by deleting some or no elements without changing the order of
 *   the remaining elements.
 *
 *   Example 1:
 *
 *   Input: arr = [1,2,3,4], difference = 1
 *   Output: 4
 *   Explanation: The longest arithmetic subsequence is [1,2,3,4].
 *
 *   Example 2:
 *
 *   Input: arr = [1,3,5,7], difference = 1
 *   Output: 1
 *   Explanation: The longest arithmetic subsequence is any single element.
 *
 *   Example 3:
 *
 *   Input: arr = [1,5,7,8,5,3,4,2,1], difference = -2
 *   Output: 4
 *   Explanation: The longest arithmetic subsequence is [7,5,3,1].
 *
 *   Constraints:
 *
 *   - 1 <= arr.length <= 10^5
 *   - -10^4 <= arr[i], difference <= 10^4
 *
 * PROBLEM
 *   Longest subsequence of arr that is arithmetic with a FIXED common difference `difference`.
 *   [1,2,3,4], d=1 -> 4      [1,3,5,7], d=1 -> 1      [1,5,7,8,5,3,4,2,1], d=-2 -> 4 (7,5,3,1)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- LIS-style DP, but the predecessor VALUE is known
 *   Classic LIS needs O(n^2) because any earlier smaller element may precede the current one. Here the
 *   previous element of a chain ending at x MUST equal x - d, so we can look it up directly:
 *        dp[x] = dp[x - d] + 1        (dp[v] = best chain length ending with VALUE v among elements seen)
 *   A HashMap<value, length> gives O(1) per element, O(n) total. Process left to right and overwrite dp[x]
 *   (the latest occurrence of a value is always at least as good for extending later elements).
 *
 * STEP 2: EDGE CASES
 *   - difference = 0 -> longest run of equal values counted across the whole array (frequency count)
 *   - negative difference ; duplicates of the same value (dp[x] overwritten with the best so far)
 *   - value overflow: x - d can overflow int near the limits -> use long keys (values up to 10^4 here)
 *   - the answer is at least 1 (any single element)
 */
public class Q119_LC1218_LongestArithmeticSubsequenceOfGivenDifference {

    // APPROACH 1: O(n^2) DP over pairs (like LIS): dp[i] = 1 + max dp[j] for j < i with arr[i] - arr[j] == d.
    // Time O(n^2)   Space O(n)
    static int quadraticDp(int[] a, int d) {
        int[] dp = new int[a.length];
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++) if ((long) a[i] - a[j] == d) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL): HashMap value -> best chain ending in that value.
    // Time O(n)   Space O(n)
    static int hashMapDp(int[] a, int d) {
        Map<Long, Integer> dp = new HashMap<>();
        int best = 0;
        for (int x : a) {
            int len = dp.getOrDefault((long) x - d, 0) + 1;
            dp.put((long) x, len);
            best = Math.max(best, len);
        }
        return best;
    }

    // APPROACH 3: Array-based DP when the value range is small and known (offset indexing).
    // Time O(n + range)   Space O(range)
    static int arrayDp(int[] a, int d, int minVal, int maxVal) {
        int[] dp = new int[maxVal - minVal + 1];
        int best = 0;
        for (int x : a) {
            long prev = (long) x - d;
            int prevLen = (prev >= minVal && prev <= maxVal) ? dp[(int) prev - minVal] : 0;
            dp[x - minVal] = prevLen + 1;
            best = Math.max(best, dp[x - minVal]);
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - LIS with a FIXED step => dictionary DP on VALUES (dp[x] = dp[x - d] + 1), O(n).
     *  - LIS with ANY step / arbitrary comparison => O(n log n) patience sorting (300, Q019).
     *  - Arithmetic subsequence with an UNKNOWN difference (1027) needs dp[i][diff] (pair DP).
     *  - Overwrite dp[x] with the latest value - it is >= any earlier one for the same x because the chain
     *    to its left only grows as we scan.
     *  - Related: 300, 673, 1027, 446 Arithmetic Slices II, 128 Longest Consecutive Sequence, 594, 1048.
     */

    public static void main(String[] args) {
        int[][] a = {{1, 2, 3, 4}, {1, 3, 5, 7}, {1, 5, 7, 8, 5, 3, 4, 2, 1}, {1, 1, 1, 1}, {3, 0, -3, 4, -4, 7, 6}, {10}, {5, 4, 3, 2, 1}, {1, 2, 4, 6, 8, 3, 5}};
        int[] d = {1, 1, -2, 0, 3, 5, 1, 2};
        int[] e = {4, 1, 4, 4, 2, 1, 1, 4};
        for (int i = 0; i < a.length; i++) {
            ck("quadraticDp", e[i], quadraticDp(a[i], d[i]));
            ck("hashMapDp", e[i], hashMapDp(a[i], d[i]));
            ck("arrayDp", e[i], arrayDp(a[i], d[i], -10, 20));
        }
        System.out.println("LC 1218: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
