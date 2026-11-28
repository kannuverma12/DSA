package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q061 | LeetCode 930 - Binary Subarrays With Sum   [Medium]
 * Topics: Array, Hash Table, Sliding Window, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 930 - Binary Subarrays With Sum)
 *   https://leetcode.com/problems/binary-subarrays-with-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a binary array nums and an integer goal, return the number of non-empty subarrays with a sum goal.
 *
 *   A subarray is a contiguous part of the array.
 *
 *   Example 1:
 *
 *   Input: nums = [1,0,1,0,1], goal = 2
 *   Output: 4
 *   Explanation: The 4 subarrays are bolded and underlined below:
 *   [1,0,1,0,1]
 *   [1,0,1,0,1]
 *   [1,0,1,0,1]
 *   [1,0,1,0,1]
 *
 *   Example 2:
 *
 *   Input: nums = [0,0,0,0,0], goal = 0
 *   Output: 15
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 3 * 10^4
 *   - nums[i] is either 0 or 1.
 *   - 0 <= goal <= nums.length
 *
 * PROBLEM
 *   Binary array nums and integer goal. Count non-empty subarrays whose sum equals goal.
 *   [1,0,1,0,1], goal=2 -> 4        [0,0,0,0,0], goal=0 -> 15
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Same question as LC 560 but values are 0/1 (non-negative!), which unlocks TWO extra techniques:
 *     (a) prefix sums + frequency map (works for any integers - Q042)
 *     (b) exact(goal) = atMost(goal) - atMost(goal - 1) with a SLIDING WINDOW (needs non-negative values)
 *     (c) since prefix sums are bounded by n, a plain int[] count array replaces the HashMap
 *   Counting trick in atMost: for every right end add (right - left + 1).
 *
 * STEP 2: EDGE CASES
 *   - goal = 0: windows of consecutive zeros (atMost(-1) must return 0)
 *   - all ones ; goal > total ones -> 0 ; single element
 *   - result up to n(n+1)/2 = 3*10^8 (still int for n = 3*10^4, but use long if n grows)
 */
public class Q061_LC0930_BinarySubarraysWithSum {

    // APPROACH 1: Brute force with running sums.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a, int goal) {
        int count = 0;
        for (int i = 0; i < a.length; i++) {
            int s = 0;
            for (int j = i; j < a.length; j++) { s += a[j]; if (s == goal) count++; }
        }
        return count;
    }

    // APPROACH 2: Prefix sum + HashMap frequency (general technique).
    // Time O(n)   Space O(n)
    static int prefixHashMap(int[] a, int goal) {
        Map<Integer, Integer> freq = new HashMap<>();
        freq.put(0, 1);
        int prefix = 0, count = 0;
        for (int x : a) {
            prefix += x;
            count += freq.getOrDefault(prefix - goal, 0);
            freq.merge(prefix, 1, Integer::sum);
        }
        return count;
    }

    // APPROACH 3: Prefix sum + int[] frequency (prefix is in [0, n]) - no hashing.
    // Time O(n)   Space O(n)
    static int prefixArray(int[] a, int goal) {
        int[] freq = new int[a.length + 1];
        freq[0] = 1;
        int prefix = 0, count = 0;
        for (int x : a) {
            prefix += x;
            if (prefix >= goal) count += freq[prefix - goal];
            freq[prefix]++;
        }
        return count;
    }

    // APPROACH 4 (OPTIMAL space): atMost(goal) - atMost(goal - 1) with a sliding window.
    // Time O(n)   Space O(1)
    static int atMostDifference(int[] a, int goal) { return atMost(a, goal) - atMost(a, goal - 1); }

    private static int atMost(int[] a, int g) {
        if (g < 0) return 0;
        int left = 0, sum = 0, count = 0;
        for (int right = 0; right < a.length; right++) {
            sum += a[right];
            while (sum > g) sum -= a[left++];
            count += right - left + 1;            // all subarrays ending at `right` with sum <= g
        }
        return count;
    }

    /*
     * TIPS & TRICKS
     *  - "Exactly K" with non-negative numbers => atMost(K) - atMost(K-1). (Also 992, 1248 Nice Subarrays.)
     *  - Prefix sum bounded by n => use an int[] instead of a HashMap.
     *  - Guard atMost with `if (g < 0) return 0`.
     *  - If negatives are possible, sliding window is invalid -> prefix map (560).
     *  - Related: 560, 1248 Count Number of Nice Subarrays, 992, 713, 1004, 525, 974, 209.
     */

    public static void main(String[] args) {
        int[][] a = {{1, 0, 1, 0, 1}, {0, 0, 0, 0, 0}, {1, 1, 1}, {0}, {1}, {0, 1, 0, 1, 0, 0, 1}, {1, 0, 0, 1}};
        int[] g = {2, 0, 2, 0, 1, 2, 1};
        int[] e = {4, 15, 2, 1, 1, 8, 6};
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(a[i], g[i]));
            ck("prefixHashMap", e[i], prefixHashMap(a[i], g[i]));
            ck("prefixArray", e[i], prefixArray(a[i], g[i]));
            ck("atMostDifference", e[i], atMostDifference(a[i], g[i]));
        }
        System.out.println("LC 930: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
