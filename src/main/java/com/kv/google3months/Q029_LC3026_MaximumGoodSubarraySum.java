package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q029 | LeetCode 3026 - Maximum Good Subarray Sum   [Medium]
 * Topics: Array, Hash Table, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3026 - Maximum Good Subarray Sum)
 *   https://leetcode.com/problems/maximum-good-subarray-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array nums of length n and a positive integer k.
 *
 *   A subarray of nums is called good if the absolute difference between its first and last element is exactly k, in other
 *   words, the subarray nums[i..j] is good if |nums[i] - nums[j]| == k.
 *
 *   Return the maximum sum of a good subarray of nums. If there are no good subarrays, return 0.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3,4,5,6], k = 1
 *   Output: 11
 *   Explanation: The absolute difference between the first and last element must be 1 for a good subarray. All the good
 *   subarrays are: [1,2], [2,3], [3,4], [4,5], and [5,6]. The maximum subarray sum is 11 for the subarray [5,6].
 *
 *   Example 2:
 *
 *   Input: nums = [-1,3,2,4,5], k = 3
 *   Output: 11
 *   Explanation: The absolute difference between the first and last element must be 3 for a good subarray. All the good
 *   subarrays are: [-1,3,2], and [2,4,5]. The maximum subarray sum is 11 for the subarray [2,4,5].
 *
 *   Example 3:
 *
 *   Input: nums = [-1,-2,-3,-4], k = 2
 *   Output: -6
 *   Explanation: The absolute difference between the first and last element must be 2 for a good subarray. All the good
 *   subarrays are: [-1,-2,-3], and [-2,-3,-4]. The maximum subarray sum is -6 for the subarray [-1,-2,-3].
 *
 *   Constraints:
 *
 *   - 2 <= nums.length <= 10^5
 *   - -10^9 <= nums[i] <= 10^9
 *   - 1 <= k <= 10^9
 *
 * PROBLEM
 *   A subarray is GOOD if |first element - last element| == k. Return the maximum sum of a good
 *   subarray, or 0 if none exists.   [1,2,3,4,5,6], k=1 -> 11 ([5,6])
 *   [-1,3,2,4,5], k=3 -> 11 ([2,4,5])        [-1,-2,-3,-4], k=2 -> -6 ([-1,-2,-3])
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Sum of a subarray [i..j] = prefix[j+1] - prefix[i]. For a fixed END j, we need a START i whose
 *   value is nums[j]+k or nums[j]-k, and we want prefix[i] as SMALL as possible.
 *   => HASH MAP: value -> minimum prefix[i] over all earlier indices i with nums[i] == value.
 *   Same family as "two sum with prefix sums": remember the best candidate per key.
 *
 * STEP 2: EDGE CASES
 *   - no good subarray -> 0 (not negative infinity)
 *   - all-negative arrays where the best answer is negative
 *   - k >= 1 so first != last (a single element is never good)
 *   - sums need long
 *   - update the map AFTER querying so that i < j strictly holds
 */
public class Q029_LC3026_MaximumGoodSubarraySum {

    // APPROACH 1: Brute force over all (i, j) with running sums.
    // Time O(n^2)   Space O(1)
    static long bruteForce(int[] a, int k) {
        long best = Long.MIN_VALUE;
        for (int i = 0; i < a.length; i++) {
            long s = a[i];
            for (int j = i + 1; j < a.length; j++) {
                s += a[j];
                if (Math.abs((long) a[i] - a[j]) == k) best = Math.max(best, s);
            }
        }
        return best == Long.MIN_VALUE ? 0 : best;
    }

    // APPROACH 2 (OPTIMAL): Prefix sums + HashMap<value, min prefix before that value>.
    // Time O(n)   Space O(n)
    static long prefixMap(int[] a, int k) {
        Map<Long, Long> minPrefix = new HashMap<>();
        long prefix = 0, best = Long.MIN_VALUE;
        for (int j = 0; j < a.length; j++) {
            // candidates for the starting element value
            Long p1 = minPrefix.get((long) a[j] + k);
            Long p2 = minPrefix.get((long) a[j] - k);
            long after = prefix + a[j];                       // prefix[j+1]
            if (p1 != null) best = Math.max(best, after - p1);
            if (p2 != null) best = Math.max(best, after - p2);
            minPrefix.merge((long) a[j], prefix, Math::min);  // prefix[j] is the sum BEFORE a[j]
            prefix = after;
        }
        return best == Long.MIN_VALUE ? 0 : best;
    }

    /*
     * TIPS & TRICKS
     *  - Subarray sum with a condition on its ENDPOINT values => iterate the right end, keep a map
     *    from "needed left value" to the BEST prefix sum (min for max-sum, etc.).
     *  - Order of operations: query first, then insert the current element.
     *  - Initialise "best" with MIN_VALUE and convert to 0 only at the end (negative answers exist).
     *  - Related: 1 Two Sum, 560, 525, 523, 974, 1590, 930, 1218 (hash + DP on values).
     */

    public static void main(String[] args) {
        int[][] a = {{1, 2, 3, 4, 5, 6}, {-1, 3, 2, 4, 5}, {-1, -2, -3, -4}, {1, 1, 1}, {5}, {10, 20, 30, 10, 5, 15}};
        int[] k = {1, 3, 2, 1, 1, 10};
        long[] e = {11, 11, -6, 0, 0, 0};
        e[5] = bruteForce(a[5], k[5]);
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(a[i], k[i]));
            ck("prefixMap", e[i], prefixMap(a[i], k[i]));
        }
        System.out.println("LC 3026: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
