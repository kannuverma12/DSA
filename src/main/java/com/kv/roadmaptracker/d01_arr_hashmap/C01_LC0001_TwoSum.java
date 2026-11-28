package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Core 1 of 10

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 1 - Two Sum   [Easy]
 * Topics: Array, Hash Table
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/two-sum/)
 *   Given an integer array nums and an integer target, return the indices of the two numbers
 *   that add up to target. Exactly one solution exists, and you may not use the same element
 *   twice. Return the indices in any order.
 *     nums = [2,7,11,15], target = 9  ->  [0,1]
 *     nums = [3,2,4],     target = 6  ->  [1,2]
 *     nums = [3,3],       target = 6  ->  [0,1]
 *   Constraints: 2 <= n <= 10^4, values and target in [-10^9, 10^9].
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "complement lookup" (the first hash-map problem everyone learns)
 *   For each x we need to know "have I already seen target - x, and where?".
 *   A loop inside a loop answers that in O(n); a hash map answers it in O(1).
 *
 * EDGE CASES
 *   - duplicates ([3,3], 6): check BEFORE inserting, so an element never pairs with itself
 *   - negatives / zero: nothing special for the map approach
 *   - target - x can overflow int only outside the constraints; use long if values were larger
 *
 * TIPS
 *   - The sorted two-pointer version needs ORIGINAL indices, so sort index pairs, not values.
 *   - Same skeleton = prefix-sum + map (LC 560), "count pairs with difference k", 4Sum II.
 */
public class C01_LC0001_TwoSum {

    /** Approach 1 - brute force. Time O(n^2), Space O(1). */
    static int[] bruteForce(int[] a, int target) {
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++)
                if (a[i] + a[j] == target) return new int[]{i, j};
        return new int[0];
    }

    /** Approach 2 - sort indices + two pointers. Time O(n log n), Space O(n). */
    static int[] sortTwoPointers(int[] a, int target) {
        Integer[] idx = new Integer[a.length];
        for (int i = 0; i < a.length; i++) idx[i] = i;
        Arrays.sort(idx, (x, y) -> Integer.compare(a[x], a[y]));
        int l = 0, r = a.length - 1;
        while (l < r) {
            long s = (long) a[idx[l]] + a[idx[r]];
            if (s == target) return new int[]{Math.min(idx[l], idx[r]), Math.max(idx[l], idx[r])};
            if (s < target) l++; else r--;
        }
        return new int[0];
    }

    /** Approach 3 - one-pass hash map (optimal). Time O(n), Space O(n). */
    static int[] hashMap(int[] a, int target) {
        Map<Integer, Integer> seen = new HashMap<>();          // value -> index
        for (int i = 0; i < a.length; i++) {
            Integer j = seen.get(target - a[i]);
            if (j != null) return new int[]{j, i};
            seen.put(a[i], i);                                  // insert AFTER the check
        }
        return new int[0];
    }

    public static void main(String[] args) {
        check(new int[]{2, 7, 11, 15}, 9);
        check(new int[]{3, 2, 4}, 6);
        check(new int[]{3, 3}, 6);
        check(new int[]{-1, -2, -3, -4, -5}, -8);
        Random rnd = new Random(1);
        for (int t = 0; t < 2000; t++) {
            int n = 2 + rnd.nextInt(12);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = rnd.nextInt(41) - 20;
            int i = rnd.nextInt(n), j;
            do { j = rnd.nextInt(n); } while (j == i);
            check(a, a[i] + a[j]);
        }
        System.out.println("LC 1: all approaches passed");
    }

    private static void check(int[] a, int target) {
        for (int[] r : new int[][]{bruteForce(a, target), sortTwoPointers(a, target), hashMap(a, target)}) {
            if (r.length != 2 || r[0] == r[1] || a[r[0]] + a[r[1]] != target)
                throw new AssertionError(Arrays.toString(a) + " t=" + target + " got " + Arrays.toString(r));
        }
    }
}
