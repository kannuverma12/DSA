package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Stretch 1 of 2

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q144 | LeetCode 974 - Subarray Sums Divisible by K   [Medium]
 * Topics: Array, Hash Table, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 974 - Subarray Sums Divisible by K)
 *   https://leetcode.com/problems/subarray-sums-divisible-by-k/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums and an integer k, return the number of non-empty subarrays that have a sum divisible by k.
 *
 *   A subarray is a contiguous part of an array.
 *
 *   Example 1:
 *
 *   Input: nums = [4,5,0,-2,-3,1], k = 5
 *   Output: 7
 *   Explanation: There are 7 subarrays with a sum divisible by k = 5:
 *   [4, 5, 0, -2, -3, 1], [5], [5, 0], [5, 0, -2, -3], [0], [0, -2, -3], [-2, -3]
 *
 *   Example 2:
 *
 *   Input: nums = [5], k = 9
 *   Output: 0
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 3 * 10^4
 *   - -10^4 <= nums[i] <= 10^4
 *   - 2 <= k <= 10^4
 *
 * PROBLEM
 *   Count the non-empty subarrays whose sum is divisible by k (k >= 2; values may be negative).
 *   [4,5,0,-2,-3,1], k=5 -> 7      [5], k=9 -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- prefix sums MODULO k + counting equal remainders
 *   sum(i..j) % k == 0  <=>  prefix[j+1] % k == prefix[i] % k.
 *   So count PAIRS of equal prefix remainders: if a remainder r appears c times, it contributes
 *   c * (c - 1) / 2 subarrays. Streaming form: for each new prefix remainder r, ans += count[r] (pairs with
 *   every earlier equal remainder), then count[r]++ - seeded with count[0] = 1 for the empty prefix.
 *   (Same family as Q042 560 and Q043 523; here we COUNT, there we looked for existence/length.)
 *
 * STEP 2: EDGE CASES
 *   - NEGATIVE numbers: Java's % can be negative -> normalise ((x % k) + k) % k  (the classic bug)
 *   - seed count[0] = 1 (subarrays starting at index 0)
 *   - large n (3 * 10^4) -> the answer needs the formula or streaming; max about n^2 / 2 ~ 4.5e8 fits int
 *   - zeros and single elements that are multiples of k
 */
public class S01_LC0974_SubarraySumsDivisibleByK {

    // APPROACH 1: Brute force - every subarray with a running sum.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a, int k) {
        int count = 0;
        for (int i = 0; i < a.length; i++) {
            long s = 0;
            for (int j = i; j < a.length; j++) { s += a[j]; if (s % k == 0) count++; }
        }
        return count;
    }

    // APPROACH 2 (OPTIMAL): Prefix remainder frequency array (k buckets), streaming count.
    // Time O(n)   Space O(k)
    static int prefixRemainders(int[] a, int k) {
        int[] count = new int[k];
        count[0] = 1;
        int rem = 0, ans = 0;
        for (int x : a) {
            rem = ((rem + x) % k + k) % k;                       // keep it in [0, k) even for negatives
            ans += count[rem]++;                                 // pairs with every earlier prefix of the same remainder
        }
        return ans;
    }

    // APPROACH 2b: Same as 560's prefix + frequency HashMap, but keyed by the prefix REMAINDER.
    //   560: count += freq[prefix - k]       (we need an earlier prefix exactly k smaller)
    //   974: count += freq[prefix % k]       (we need an earlier prefix with the SAME remainder)
    // Time O(n)   Space O(min(n, k))
    static int prefixRemainderMap(int[] nums, int k) {
        // remFreq: remainder -> how many prefixes so far had this remainder
        Map<Integer, Integer> remFreq = new HashMap<>();
        remFreq.put(0, 1);                                // empty prefix has remainder 0
        int rem = 0;                                      // (sum of nums[0..i]) % k, always in [0, k)
        int count = 0;
        for (int num : nums) {
            // (rem + num) % k can be negative in Java (e.g. -3 % 5 == -3); "+ k) % k" moves it into [0, k)
            rem = ((rem + num) % k + k) % k;
            count += remFreq.getOrDefault(rem, 0);        // every earlier prefix with the same rem ends a valid subarray here
            remFreq.merge(rem, 1, Integer::sum);          // add the current prefix AFTER counting
        }
        return count;
    }

    // APPROACH 3: Count remainders first, then add c * (c - 1) / 2 per remainder.
    // Time O(n + k)   Space O(k)
    static int pairFormula(int[] a, int k) {
        long[] count = new long[k];
        count[0] = 1;
        int rem = 0;
        for (int x : a) { rem = ((rem + x) % k + k) % k; count[rem]++; }
        long ans = 0;
        for (long c : count) ans += c * (c - 1) / 2;
        return (int) ans;
    }

    /*
     * TIPS & TRICKS
     *  - "Number of subarrays with sum divisible by k" => equal prefix remainders; count pairs (c choose 2).
     *  - Always normalise negative remainders: ((x % k) + k) % k.
     *  - Seed the empty prefix: count[0] = 1.
     *  - Q042 560 uses prefix[j] - prefix[i] == K (exact), Q043 523 asks existence with length >= 2, this asks
     *    COUNT of multiples - same skeleton, different bookkeeping.
     *  - Related: 523, 560, 525, 1590 Make Sum Divisible by P, 2364, 1830, 1524, 1497 Check If Array Pairs Are
     *    Divisible by k.
     */

    public static void main(String[] args) {
        int[][] a = {{4, 5, 0, -2, -3, 1}, {5}, {0, 0, 0}, {-1, 2, 9}, {1, 2, 3}, {7, -5, 5, -8, -6, 6, -4, 7, -8, -7}, {2, -2, 2, -4}};
        int[] k = {5, 9, 3, 2, 3, 6, 6};
        for (int i = 0; i < a.length; i++) {
            int e = bruteForce(a[i], k[i]);
            ck("prefixRemainders", e, prefixRemainders(a[i], k[i]));
            ck("prefixRemainderMap", e, prefixRemainderMap(a[i], k[i]));
            ck("pairFormula", e, pairFormula(a[i], k[i]));
        }
        ck("known1", 7, prefixRemainders(a[0], 5));
        ck("known2", 0, prefixRemainders(a[1], 9));
        System.out.println("LC 974: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
