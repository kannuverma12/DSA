package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q043 | LeetCode 523 - Continuous Subarray Sum   [Medium]
 * Topics: Array, Hash Table, Math, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 523 - Continuous Subarray Sum)
 *   https://leetcode.com/problems/continuous-subarray-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums and an integer k, return true if nums has a good subarray or false otherwise.
 *
 *   A good subarray is a subarray where:
 *
 *   - its length is at least two, and
 *   - the sum of the elements of the subarray is a multiple of k.
 *
 *   Note that:
 *
 *   - A subarray is a contiguous part of the array.
 *   - An integer x is a multiple of k if there exists an integer n such that x = n * k. 0 is always a multiple of k.
 *
 *   Example 1:
 *
 *   Input: nums = [23,2,4,6,7], k = 6
 *   Output: true
 *   Explanation: [2, 4] is a continuous subarray of size 2 whose elements sum up to 6.
 *
 *   Example 2:
 *
 *   Input: nums = [23,2,6,4,7], k = 6
 *   Output: true
 *   Explanation: [23, 2, 6, 4, 7] is an continuous subarray of size 5 whose elements sum up to 42.
 *   42 is a multiple of 6 because 42 = 7 * 6 and 7 is an integer.
 *
 *   Example 3:
 *
 *   Input: nums = [23,2,6,4,7], k = 13
 *   Output: false
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - 0 <= nums[i] <= 10^9
 *   - 0 <= sum(nums[i]) <= 2^31 - 1
 *   - 1 <= k <= 2^31 - 1
 *
 * PROBLEM
 *   Is there a subarray of LENGTH >= 2 whose sum is a multiple of k (0 counts as a multiple)?
 *   [23,2,4,6,7], k=6 -> true ([2,4])      [23,2,6,4,7], k=13 -> false
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Sum divisible by k" => work with prefix sums MODULO k. sum(i..j) % k == 0
 *   <=> P[j+1] % k == P[i] % k. So we need two equal remainders at indices at least 2 apart.
 *   Store the EARLIEST index of every remainder; seed {0 : -1} for a subarray starting at 0.
 *   The length >= 2 condition: current index - stored index >= 2 (do NOT overwrite the stored index).
 *
 * STEP 2: EDGE CASES
 *   - length-1 subarrays do not count: [5], k=5 -> false ; [0] -> false
 *   - [0, 0] -> true (sum 0 is a multiple of anything)
 *   - negative numbers: Java's % can be negative -> normalise ((x % k) + k) % k
 *   - k = 1 with >= 2 elements -> always true
 *   - big prefix sums -> reduce modulo k as you go (avoid overflow)
 */
public class Q043_LC0523_ContinuousSubarraySum {

    // APPROACH 1: Brute force - all subarrays of length >= 2.
    // Time O(n^2)   Space O(1)
    static boolean bruteForce(int[] a, int k) {
        for (int i = 0; i < a.length; i++) {
            long s = a[i];
            for (int j = i + 1; j < a.length; j++) {
                s += a[j];
                if (s % k == 0) return true;
            }
        }
        return false;
    }

    // APPROACH 2 (OPTIMAL): Prefix remainder + first-index map.
    // Time O(n)   Space O(min(n, k))
    static boolean prefixModMap(int[] a, int k) {
        Map<Integer, Integer> first = new HashMap<>();
        first.put(0, -1);
        int rem = 0;
        for (int i = 0; i < a.length; i++) {
            rem = ((rem + a[i]) % k + k) % k;
            Integer prev = first.get(rem);
            if (prev == null) first.put(rem, i);
            else if (i - prev >= 2) return true;
        }
        return false;
    }

    // APPROACH 3: Same idea, with the "previous remainder" delayed by one step (no first-index
    // stored for length checks). We insert prefix[i-1] only AFTER checking prefix[i].
    // Time O(n)   Space O(min(n, k))
    static boolean delayedInsertSet(int[] a, int k) {
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        int prevRem = 0, rem;
        for (int x : a) {
            rem = ((prevRem + x) % k + k) % k;
            if (seen.contains(rem)) return true;      // an earlier prefix (>= 2 elements back) matches
            seen.add(prevRem);                        // make the previous prefix available next round
            prevRem = rem;
        }
        return false;
    }

    /*
     * TIPS & TRICKS
     *  - "Subarray sum multiple of / divisible by k" => equal prefix remainders. Same family:
     *    974 (count them: freq map), 1590 Make Sum Divisible by P, 437.
     *  - Negative remainders: ((x % k) + k) % k.
     *  - "Length at least 2" => compare indices, and keep the EARLIEST occurrence.
     *  - Seeding {0: -1} is the standard "empty prefix" trick - same as {0: 1} in 560.
     */

    public static void main(String[] args) {
        int[][] a = {{23, 2, 4, 6, 7}, {23, 2, 6, 4, 7}, {23, 2, 6, 4, 7}, {5, 0, 0, 0}, {0}, {1, 0}, {0, 0}, {5, 5}, {-1, -2, -3}, {1, 2, 12}, {6}};
        int[] k = {6, 6, 13, 3, 1, 2, 7, 10, 3, 6, 6};
        boolean[] e = {true, true, false, true, false, false, true, true, true, false, false};
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(a[i], k[i]));
            ck("prefixModMap", e[i], prefixModMap(a[i], k[i]));
            ck("delayedInsertSet", e[i], delayedInsertSet(a[i], k[i]));
        }
        System.out.println("LC 523: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
