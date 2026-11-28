package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Core 8 of 10

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * LeetCode 15 - 3Sum   [Medium]
 * Topics: Array, Two Pointers, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 15 - 3Sum)
 *   https://leetcode.com/problems/3sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums, return all the triplets [nums[i], nums[j], nums[k]] such that i != j, i != k, and j != k,
 *   and nums[i] + nums[j] + nums[k] == 0.
 *
 *   Notice that the solution set must not contain duplicate triplets.
 *
 *   Example 1:
 *
 *   Input: nums = [-1,0,1,2,-1,-4]
 *   Output: [[-1,-1,2],[-1,0,1]]
 *   Explanation:
 *   nums[0] + nums[1] + nums[2] = (-1) + 0 + 1 = 0.
 *   nums[1] + nums[2] + nums[4] = 0 + 1 + (-1) = 0.
 *   nums[0] + nums[3] + nums[4] = (-1) + 2 + (-1) = 0.
 *   The distinct triplets are [-1,0,1] and [-1,-1,2].
 *   Notice that the order of the output and the order of the triplets does not matter.
 *
 *   Example 2:
 *
 *   Input: nums = [0,1,1]
 *   Output: []
 *   Explanation: The only possible triplet does not sum up to 0.
 *
 *   Example 3:
 *
 *   Input: nums = [0,0,0]
 *   Output: [[0,0,0]]
 *   Explanation: The only possible triplet sums up to 0.
 *
 *   Constraints:
 *
 *   - 3 <= nums.length <= 3000
 *   - -10^5 <= nums[i] <= 10^5
 *
 * PROBLEM
 *   Return all UNIQUE triplets [a,b,c] in nums with a+b+c == 0 (distinct indices).
 *   [-1,0,1,2,-1,-4] -> [[-1,-1,2],[-1,0,1]]
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN
 * -------------------------------------------------------------------------------------
 *   "k-Sum" family. Reduction ladder:
 *       2Sum  = hash map O(n)  OR  sorted + two pointers O(n)
 *       3Sum  = fix one number, solve 2Sum on the rest         -> O(n^2)
 *       4Sum  = fix two numbers, solve 2Sum                    -> O(n^3)
 *       kSum  = recursion that reduces k until 2.
 *   The hard part of 3Sum is NOT the sum, it is AVOIDING DUPLICATE TRIPLETS.
 *   Sorting makes duplicates adjacent, so skipping them is trivial.
 *
 * STEP 2: EDGE CASES
 *   - fewer than 3 elements -> []
 *   - all zeros [0,0,0,0] -> exactly one triplet [0,0,0]
 *   - all positive or all negative -> []
 *   - many duplicates; skipping must still allow [-1,-1,2] (same value used twice,
 *     but from DIFFERENT indices)
 *   - int overflow is not an issue at LC constraints but use long if values are 1e9.
 *
 * -------------------------------------------------------------------------------------
 * SOLUTIONS
 * -------------------------------------------------------------------------------------
 */
public class C08_LC0015_ThreeSum {

    // ---------------------------------------------------------------------------------
    // APPROACH 1: Brute force with a Set for dedup
    // ---------------------------------------------------------------------------------
    // Try all i<j<k; sort the triplet so [-1,0,1] and [0,1,-1] collapse to one key.
    // Time : O(n^3)  (+ log factor for tiny sort)       Space: O(#triplets)
    static List<List<Integer>> bruteForce(int[] nums) {
        Set<List<Integer>> out = new HashSet<>();
        int n = nums.length;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                for (int k = j + 1; k < n; k++)
                    if (nums[i] + nums[j] + nums[k] == 0) {
                        List<Integer> t = Arrays.asList(nums[i], nums[j], nums[k]);
                        t.sort(null);
                        out.add(t);
                    }
        return new ArrayList<>(out);
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 2: Fix i, hash set for the 2Sum part
    // ---------------------------------------------------------------------------------
    // For each i, scan j and look up -(nums[i]+nums[j]) in a set of earlier values.
    // Sorting first + a Set<List> still needed for dedup.
    // Time : O(n^2)      Space: O(n) for the set + output
    static List<List<Integer>> hashSet(int[] nums) {
        Arrays.sort(nums);
        Set<List<Integer>> out = new HashSet<>();
        for (int i = 0; i < nums.length; i++) {
            Set<Integer> seen = new HashSet<>();
            for (int j = i + 1; j < nums.length; j++) {
                int need = -nums[i] - nums[j];
                if (seen.contains(need)) {
                    out.add(Arrays.asList(nums[i], need, nums[j]));   // sorted order guaranteed
                }
                seen.add(nums[j]);
            }
        }
        return new ArrayList<>(out);
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 3 (OPTIMAL, expected answer): Sort + fix i + two pointers
    // ---------------------------------------------------------------------------------
    // 1. Sort.
    // 2. For each i (skip equal neighbours), put lo = i+1, hi = n-1.
    // 3. sum < 0 -> lo++ (need bigger),  sum > 0 -> hi-- (need smaller),
    //    sum == 0 -> record, then skip duplicates on BOTH sides.
    // Time : O(n log n + n^2) = O(n^2)      Space: O(1) extra (ignoring output / sort)
    // Early exit: if nums[i] > 0 no triplet can start here (all later numbers >= it).
    static List<List<Integer>> twoPointers(int[] nums) {
        Arrays.sort(nums);
        List<List<Integer>> out = new ArrayList<>();
        int n = nums.length;
        for (int i = 0; i < n - 2; i++) {
            if (nums[i] > 0) break;                              // pruning
            if (i > 0 && nums[i] == nums[i - 1]) continue;      // dedup first element
            int lo = i + 1, hi = n - 1;
            while (lo < hi) {
                int sum = nums[i] + nums[lo] + nums[hi];
                if (sum < 0) lo++;
                else if (sum > 0) hi--;
                else {
                    out.add(Arrays.asList(nums[i], nums[lo], nums[hi]));
                    lo++; hi--;
                    while (lo < hi && nums[lo] == nums[lo - 1]) lo++;   // dedup second
                    while (lo < hi && nums[hi] == nums[hi + 1]) hi--;   // dedup third
                }
            }
        }
        return out;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 4: "No-sort" hash map variant (good when you cannot reorder input)
    // ---------------------------------------------------------------------------------
    // Count occurrences; for each distinct pair (a<=b) look for c >= b so triplets are
    // generated once. Time O(n^2), Space O(n). Mentioned for completeness.
    static List<List<Integer>> countMap(int[] nums) {
        Map<Integer, Integer> cnt = new HashMap<>();
        for (int x : nums) cnt.merge(x, 1, Integer::sum);
        int[] keys = cnt.keySet().stream().mapToInt(Integer::intValue).sorted().toArray();
        List<List<Integer>> out = new ArrayList<>();
        for (int i = 0; i < keys.length; i++) {
            for (int j = i; j < keys.length; j++) {
                int a = keys[i], b = keys[j], c = -a - b;
                if (c < b || !cnt.containsKey(c)) continue;      // enforce a <= b <= c
                // multiplicity check: a value used twice/thrice must occur that many times
                if (a == b && b == c) { if (cnt.get(a) >= 3) out.add(Arrays.asList(a, b, c)); }
                else if (a == b)      { if (cnt.get(a) >= 2) out.add(Arrays.asList(a, b, c)); }
                else if (b == c)      { if (cnt.get(b) >= 2) out.add(Arrays.asList(a, b, c)); }
                else                  { out.add(Arrays.asList(a, b, c)); }
            }
        }
        return out;
    }

    /*
     * -------------------------------------------------------------------------------
     * TIPS & TRICKS
     * -------------------------------------------------------------------------------
     *  - "Find pairs/triplets with a sum" + order does not matter => SORT + TWO POINTERS.
     *  - Dedup rule of thumb: after sorting, skip a value if it equals the previous one
     *    AT THE SAME LOOP LEVEL (i-level, lo-level, hi-level).
     *       outer: if (i>0 && a[i]==a[i-1]) continue;      <- compare with PREVIOUS
     *       inner: after a hit move pointers, then skip repeats.
     *  - Do not use `i < j` dedup on values only at the outer level and forget the inner
     *    level - classic WA on [0,0,0,0] returning duplicates.
     *  - Same skeleton: 16 (3Sum Closest, track |diff|), 18 (4Sum), 167 (Two Sum II),
     *    259 (3Sum Smaller), 11 (Container With Most Water - pointers move on a greedy rule).
     */

    public static void main(String[] args) {
        int[][] tests = {
            {-1, 0, 1, 2, -1, -4}, {0, 1, 1}, {0, 0, 0}, {0, 0, 0, 0}, {}, {1, 2, -2, -1},
            {-2, 0, 0, 2, 2}, {3, 0, -2, -1, 1, 2}, {-4, -2, -2, -2, 0, 1, 2, 2, 2, 3, 3, 4, 4, 6, 6}
        };
        for (int[] t : tests) {
            Set<List<Integer>> expected = new HashSet<>(bruteForce(t.clone()));
            check("hashSet", expected, hashSet(t.clone()));
            check("twoPointers", expected, twoPointers(t.clone()));
            check("countMap", expected, countMap(t.clone()));
        }
        System.out.println("LC 15: all approaches passed");
    }

    private static void check(String name, Set<List<Integer>> expected, List<List<Integer>> got) {
        Set<List<Integer>> g = new HashSet<>(got);
        if (g.size() != got.size() || !g.equals(expected)) {
            throw new AssertionError(name + " expected " + expected + " got " + got);
        }
    }
}
