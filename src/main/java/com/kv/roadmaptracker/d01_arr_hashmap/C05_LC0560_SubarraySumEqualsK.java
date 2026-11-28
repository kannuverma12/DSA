package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Core 5 of 10

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q042 | LeetCode 560 - Subarray Sum Equals K   [Medium]
 * Topics: Array, Hash Table, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 560 - Subarray Sum Equals K)
 *   https://leetcode.com/problems/subarray-sum-equals-k/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of integers nums and an integer k, return the total number of subarrays whose sum equals to k.
 *
 *   A subarray is a contiguous non-empty sequence of elements within an array.
 *
 *   Example 1:
 *
 *   Input: nums = [1,1,1], k = 2
 *   Output: 2
 *
 *   Example 2:
 *
 *   Input: nums = [1,2,3], k = 3
 *   Output: 2
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 2 * 10^4
 *   - -1000 <= nums[i] <= 1000
 *   - -10^7 <= k <= 10^7
 *
 * PROBLEM
 *   Count the contiguous subarrays whose sum equals k.   [1,1,1], k=2 -> 2    [1,2,3], k=3 -> 2
 *   The array may contain NEGATIVES and zeros.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the single most reusable prefix-sum trick
 *   sum(i..j) = P[j+1] - P[i].   We want P[j+1] - P[i] == k  =>  P[i] == P[j+1] - k.
 *   Walk j left to right; maintain a HashMap<prefixValue, how many times seen>. The number of valid
 *   start points for this end = freq[currentPrefix - k]. Seed the map with {0: 1} (empty prefix).
 *   WHY NOT SLIDING WINDOW? Negatives break monotonicity: extending the window can decrease the
 *   sum, so two pointers cannot decide when to shrink.
 *
 * STEP 2: EDGE CASES
 *   - k = 0 with zeros (many subarrays) ; negative numbers ; k negative
 *   - single element equal to k ; no match -> 0
 *   - forgetting the seed {0:1} (misses subarrays that start at index 0)
 *   - update the map AFTER counting (so an empty subarray isn't counted when k = 0)
 *   - sums up to 2e7 fit in int (use long if constraints grow)
 */
public class C05_LC0560_SubarraySumEqualsK {

    // APPROACH 1: Brute force - recompute every subarray sum.
    // Time O(n^3)   Space O(1)
    static int bruteForce(int[] a, int k) {
        int count = 0;
        for (int i = 0; i < a.length; i++)
            for (int j = i; j < a.length; j++) {
                int s = 0;
                for (int x = i; x <= j; x++) s += a[x];
                if (s == k) count++;
            }
        return count;
    }

    // APPROACH 2: Running sum per start (drop the innermost loop).
    // Time O(n^2)   Space O(1)
    static int quadratic(int[] a, int k) {
        int count = 0;
        for (int i = 0; i < a.length; i++) {
            int s = 0;
            for (int j = i; j < a.length; j++) {
                s += a[j];
                if (s == k) count++;
            }
        }
        return count;
    }

    // APPROACH 3 (OPTIMAL): Prefix sum + frequency HashMap.
    // Time O(n)   Space O(n)
    static int prefixHashMap(int[] a, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        freq.put(0, 1);
        int prefix = 0, count = 0;
        for (int x : a) {
            prefix += x;
            count += freq.getOrDefault(prefix - k, 0);
            freq.merge(prefix, 1, Integer::sum);
        }
        return count;
    }

    /*
     * TIPS & TRICKS
     *  - "COUNT subarrays with sum K (negatives allowed)" => prefix sums + hash of frequencies.
     *  - Non-negative arrays: sliding window works (209, 713, 930 via atMost(K) - atMost(K-1)).
     *  - Template: seed {0:1}; for each element: prefix += x; ans += map[prefix - k]; map[prefix]++.
     *  - Variation by what you need: count -> frequency, longest -> FIRST index (525), shortest -> LAST
     *    index, exists -> set, modulo conditions -> store prefix % k (523, 974, 1590).
     */

    public static void main(String[] args) {
        int[][] a = {{1, 1, 1}, {1, 2, 3}, {1}, {1, -1, 0}, {0, 0, 0}, {3, 4, 7, 2, -3, 1, 4, 2}, {-1, -1, 1}, {}};
        int[] k = {2, 3, 0, 0, 0, 7, 0, 0};
        int[] e = {2, 2, 0, 3, 6, 4, 1, 0};
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(a[i], k[i]));
            ck("quadratic", e[i], quadratic(a[i], k[i]));
            ck("prefixHashMap", e[i], prefixHashMap(a[i], k[i]));
        }
        System.out.println("LC 560: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
