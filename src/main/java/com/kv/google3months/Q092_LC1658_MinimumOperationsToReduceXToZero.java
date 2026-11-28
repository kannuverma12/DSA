package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q092 | LeetCode 1658 - Minimum Operations to Reduce X to Zero   [Medium]
 * Topics: Array, Hash Table, Binary Search, Sliding Window, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1658 - Minimum Operations to Reduce X to Zero)
 *   https://leetcode.com/problems/minimum-operations-to-reduce-x-to-zero/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array nums and an integer x. In one operation, you can either remove the leftmost or the
 *   rightmost element from the array nums and subtract its value from x. Note that this modifies the array for future
 *   operations.
 *
 *   Return the minimum number of operations to reduce x to exactly 0 if it is possible, otherwise, return -1.
 *
 *   Example 1:
 *
 *   Input: nums = [1,1,4,2,3], x = 5
 *   Output: 2
 *   Explanation: The optimal solution is to remove the last two elements to reduce x to zero.
 *
 *   Example 2:
 *
 *   Input: nums = [5,6,7,8,9], x = 4
 *   Output: -1
 *
 *   Example 3:
 *
 *   Input: nums = [3,2,20,1,1,3], x = 10
 *   Output: 5
 *   Explanation: The optimal solution is to remove the last three elements and the first two elements (5 operations in
 *   total) to reduce x to zero.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - 1 <= nums[i] <= 10^4
 *   - 1 <= x <= 10^9
 *
 * PROBLEM
 *   Each operation removes the LEFTMOST or RIGHTMOST element of nums and subtracts it from x. Return the
 *   minimum number of operations to bring x to exactly 0, or -1.
 *   [1,1,4,2,3], x=5 -> 2 (3 + 2)      [5,6,7,8,9], x=4 -> -1      [3,2,20,1,1,3], x=10 -> 5
 *
 * STEP 1: RECOGNISE THE PATTERN  -- invert the problem ("complement window")
 *   Removed elements = a PREFIX + a SUFFIX with total sum x. What REMAINS is a contiguous MIDDLE subarray
 *   with sum = total - x. Minimising operations = MAXIMISING the length of that middle subarray.
 *   "Longest subarray with sum == target (non-negative values)" => SLIDING WINDOW (or prefix sum + hash).
 *   The reframing is the real insight; the rest is Q042/Q061 territory.
 *
 * STEP 2: EDGE CASES
 *   - target = total - x < 0 -> -1 ; target == 0 -> remove everything (answer n) when sum == x
 *   - x equals the whole sum ; x larger than the sum ; single element
 *   - no subarray with that sum -> -1 ; long sums not needed under constraints but use long for safety
 */
public class Q092_LC1658_MinimumOperationsToReduceXToZero {

    // APPROACH 1: Brute force - try every (prefix length i, suffix length j) combination.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a, int x) {
        int n = a.length, best = Integer.MAX_VALUE;
        long total = 0;
        for (int v : a) total += v;
        long prefix = 0;
        for (int i = 0; i <= n; i++) {                           // use first i elements
            if (i > 0) prefix += a[i - 1];
            long suffix = 0;
            for (int j = 0; i + j <= n; j++) {                   // use last j elements
                if (j > 0) suffix += a[n - j];
                if (prefix + suffix == x) best = Math.min(best, i + j);
            }
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    // APPROACH 2: Longest subarray with sum = total - x via prefix sums + HashMap (first index).
    // Time O(n)   Space O(n)
    static int prefixMap(int[] a, int x) {
        long total = 0;
        for (int v : a) total += v;
        long target = total - x;
        if (target < 0) return -1;
        Map<Long, Integer> first = new HashMap<>();
        first.put(0L, -1);
        long prefix = 0;
        int longest = target == 0 ? 0 : -1;                      // target 0: the remaining middle may be EMPTY
        for (int i = 0; i < a.length; i++) {
            prefix += a[i];
            Integer start = first.get(prefix - target);
            if (start != null) longest = Math.max(longest, i - start);
            first.putIfAbsent(prefix, i);
        }
        return longest == -1 ? -1 : a.length - longest;
    }

    // APPROACH 3 (OPTIMAL): Sliding window for the longest subarray with sum == target (values are positive).
    // Time O(n)   Space O(1)
    static int slidingWindow(int[] a, int x) {
        long total = 0;
        for (int v : a) total += v;
        long target = total - x;
        if (target < 0) return -1;
        int left = 0, longest = target == 0 ? 0 : -1;            // target 0: the remaining middle may be EMPTY
        long sum = 0;
        for (int right = 0; right < a.length; right++) {
            sum += a[right];
            while (sum > target) sum -= a[left++];
            if (sum == target) longest = Math.max(longest, right - left + 1);
        }
        return longest == -1 ? -1 : a.length - longest;
    }

    /*
     * TIPS & TRICKS
     *  - "Take from BOTH ends" => think of what is LEFT: a contiguous middle. Flip min-removed into
     *    max-remaining (also 1423 Maximum Points You Can Obtain from Cards: min-sum window of size n-k).
     *  - Positive numbers + exact-sum window => two pointers; otherwise prefix map.
     *  - With target == 0 an EMPTY middle is allowed (answer n): the window logic handles it because the
     *    window may have length 0 only if the sum is 0 - treat explicitly if nums could contain zeros.
     *  - Related: 1423, 209, 560, 862, 525, 930, 713, 1052.
     */

    public static void main(String[] args) {
        int[][] a = {{1, 1, 4, 2, 3}, {5, 6, 7, 8, 9}, {3, 2, 20, 1, 1, 3}, {1, 1}, {5}, {5}, {8828, 9581, 9323, 5, 3, 1, 2}, {1, 2, 3}, {2, 3, 1, 1, 1}};
        int[] x = {5, 4, 10, 3, 5, 3, 134365, 6, 3};
        for (int i = 0; i < a.length; i++) {
            int e = bruteForce(a[i], x[i]);
            ck("prefixMap", e, prefixMap(a[i], x[i]));
            ck("slidingWindow", e, slidingWindow(a[i], x[i]));
        }
        ck("known1", 2, slidingWindow(a[0], 5));
        ck("known2", -1, slidingWindow(a[1], 4));
        ck("known3", 5, slidingWindow(a[2], 10));
        System.out.println("LC 1658: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
