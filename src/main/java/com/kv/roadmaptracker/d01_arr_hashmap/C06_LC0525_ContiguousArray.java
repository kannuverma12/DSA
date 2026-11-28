package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Core 6 of 10

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q021 | LeetCode 525 - Contiguous Array   [Medium]
 * Topics: Array, Hash Table, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 525 - Contiguous Array)
 *   https://leetcode.com/problems/contiguous-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a binary array nums, return the maximum length of a contiguous subarray with an equal number of 0 and 1.
 *
 *   Example 1:
 *
 *   Input: nums = [0,1]
 *   Output: 2
 *   Explanation: [0, 1] is the longest contiguous subarray with an equal number of 0 and 1.
 *
 *   Example 2:
 *
 *   Input: nums = [0,1,0]
 *   Output: 2
 *   Explanation: [0, 1] (or [1, 0]) is a longest contiguous subarray with equal number of 0 and 1.
 *
 *   Example 3:
 *
 *   Input: nums = [0,1,1,1,1,1,0,0,0]
 *   Output: 6
 *   Explanation: [1,1,1,0,0,0] is the longest contiguous subarray with equal number of 0 and 1.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - nums[i] is either 0 or 1.
 *
 * PROBLEM
 *   Binary array. Return the length of the longest contiguous subarray with equal 0s and 1s.
 *   [0,1] -> 2     [0,1,0] -> 2     [0,1,1,1,1,1,0,0,0] -> 6
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Equal count of two kinds" => map 0 -> -1 and 1 -> +1. Then "equal" means "sum == 0".
 *   "Subarray with sum 0 / sum K" => PREFIX SUM + HASH MAP of first occurrence:
 *   prefix[j] == prefix[i] means a[i+1..j] sums to 0. Store the EARLIEST index for each prefix
 *   value to maximise length. Seed map {0 : -1} for subarrays starting at index 0.
 *
 * STEP 2: EDGE CASES
 *   - no valid subarray -> 0 ([0,0,0])
 *   - whole array balanced
 *   - forgetting the seed {0:-1} (misses prefixes starting at 0)
 *   - store FIRST index only (do not overwrite)
 */
public class C06_LC0525_ContiguousArray {

    // APPROACH 1: Brute force - count 0s and 1s for every (i, j).
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a) {
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            int bal = 0;
            for (int j = i; j < a.length; j++) {
                bal += a[j] == 1 ? 1 : -1;
                if (bal == 0) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL): Prefix balance + HashMap of first index.
    // Time O(n)   Space O(n)
    static int prefixMap(int[] a) {
        Map<Integer, Integer> first = new HashMap<>();
        first.put(0, -1);
        int bal = 0, best = 0;
        for (int i = 0; i < a.length; i++) {
            bal += a[i] == 1 ? 1 : -1;
            Integer prev = first.putIfAbsent(bal, i);   // stores i only the FIRST time; returns the old index (or null)
            if (prev != null) 
                best = Math.max(best, i - prev);
        }
        return best;
    }

    // APPROACH 3 (OPTIMAL, no hashing): the balance lies in [-n, n], so use an array.
    // Time O(n)   Space O(n) but a tight int[] (faster constants)
    static int prefixArray(int[] a) {
        int n = a.length;
        int[] first = new int[2 * n + 1];
        java.util.Arrays.fill(first, -2);
        first[n] = -1;
        int bal = 0, best = 0;
        for (int i = 0; i < n; i++) {
            bal += a[i] == 1 ? 1 : -1;
            if (first[bal + n] == -2) first[bal + n] = i;
            else best = Math.max(best, i - first[bal + n]);
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "equal number of A and B" => transform to +1 / -1 and ask for sum == 0.
     *  - "subarray sum equals K" => prefix[j] - K seen before? (560); K = 0 here.
     *  - Longest => store FIRST occurrence; count of subarrays => store FREQUENCY.
     *  - Related: 560, 523, 974, 930, 1590, 3026, 1124 Longest Well-Performing Interval.
     */

    public static void main(String[] args) {
        int[][] a = {{0, 1}, {0, 1, 0}, {0, 1, 1, 1, 1, 1, 0, 0, 0}, {0, 0, 0}, {1}, {1, 1, 0, 0, 1, 1, 0, 0}, {0, 0, 1, 0, 0, 0, 1, 1}};
        int[] e = {2, 2, 6, 0, 0, 8, 6};
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(a[i]));
            ck("prefixMap", e[i], prefixMap(a[i]));
            ck("prefixArray", e[i], prefixArray(a[i]));
        }
        System.out.println("LC 525: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
