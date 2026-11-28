package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Stretch 2 of 2

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * Q089 | LeetCode 41 - First Missing Positive   [Hard]
 * Topics: Array, Hash Table
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 41 - First Missing Positive)
 *   https://leetcode.com/problems/first-missing-positive/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an unsorted integer array nums. Return the smallest positive integer that is not present in nums.
 *
 *   You must implement an algorithm that runs in O(n) time and uses O(1) auxiliary space.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,0]
 *   Output: 3
 *   Explanation: The numbers in the range [1,2] are all in the array.
 *
 *   Example 2:
 *
 *   Input: nums = [3,4,-1,1]
 *   Output: 2
 *   Explanation: 1 is in the array but 2 is missing.
 *
 *   Example 3:
 *
 *   Input: nums = [7,8,9,11,12]
 *   Output: 1
 *   Explanation: The smallest positive integer 1 is missing.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - -2^31 <= nums[i] <= 2^31 - 1
 *
 * PROBLEM
 *   Unsorted int[] nums. Return the smallest MISSING POSITIVE integer in O(n) time and O(1) extra space.
 *   [1,2,0] -> 3     [3,4,-1,1] -> 2     [7,8,9,11,12] -> 1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the answer lives in [1, n + 1]
 *   With n numbers, the first missing positive is at most n + 1 (pigeonhole). So only values in [1, n]
 *   matter; everything else (<= 0 or > n) is noise.
 *   Idea: use the ARRAY ITSELF as a hash set (index i represents value i + 1):
 *       (a) CYCLIC SORT: swap each value v in [1, n] into slot v - 1; then the first index where
 *           a[i] != i + 1 gives the answer i + 1.
 *       (b) SIGN MARKING: replace noise by n + 1, then negate a[|v| - 1] to mark v as present; the first
 *           positive slot reveals the answer.
 *
 * STEP 2: EDGE CASES
 *   - empty array -> 1 ; all negatives -> 1 ; [1] -> 2 ; [1,2,3] -> 4 (complete: answer is n + 1)
 *   - duplicates ([1,1]): the cyclic-sort swap loop must check a[v - 1] != v to avoid an INFINITE LOOP
 *   - Integer.MIN_VALUE / MAX_VALUE noise values ; never negate an already negative marker twice
 */
public class S02_LC0041_FirstMissingPositive {

    // APPROACH 1: Sort and scan.
    // Time O(n log n)   Space O(1) / O(n)
    static int sorting(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int expect = 1;
        for (int x : a) if (x == expect) expect++;               // duplicates / negatives are skipped
        return expect;
    }

    // APPROACH 2: HashSet, then count up from 1.
    // Time O(n)   Space O(n)
    static int hashSet(int[] nums) {
        Set<Integer> set = new HashSet<>();
        for (int x : nums) set.add(x);
        int i = 1;
        while (set.contains(i)) i++;
        return i;
    }

    // APPROACH 3: Boolean presence array of size n + 1.
    // Time O(n)   Space O(n)
    static int presenceArray(int[] nums) {
        int n = nums.length;
        boolean[] seen = new boolean[n + 2];
        for (int x : nums) if (x >= 1 && x <= n) seen[x] = true;
        for (int i = 1; i <= n + 1; i++) if (!seen[i]) return i;
        return n + 1;
    }

    // APPROACH 4 (OPTIMAL): Cyclic sort - place each value v at index v - 1.
    // Time O(n) (each swap puts one value in its final place)   Space O(1) (mutates the array)
    static int cyclicSort(int[] nums) {
        int[] a = nums.clone();
        int n = a.length;
        for (int i = 0; i < n; i++) {
            while (a[i] >= 1 && a[i] <= n && a[a[i] - 1] != a[i]) {
                int j = a[i] - 1, t = a[j];
                a[j] = a[i];
                a[i] = t;
            }
        }
        for (int i = 0; i < n; i++) if (a[i] != i + 1) return i + 1;
        return n + 1;
    }

    // APPROACH 5 (OPTIMAL): Sign marking.
    // Time O(n)   Space O(1) (mutates the array)
    static int signMarking(int[] nums) {
        int[] a = nums.clone();
        int n = a.length;
        for (int i = 0; i < n; i++) if (a[i] <= 0 || a[i] > n) a[i] = n + 1;       // neutralise noise
        for (int i = 0; i < n; i++) {
            int v = Math.abs(a[i]);
            if (v <= n && a[v - 1] > 0) a[v - 1] = -a[v - 1];                      // mark v as present
        }
        for (int i = 0; i < n; i++) if (a[i] > 0) return i + 1;
        return n + 1;
    }

    /*
     * TIPS & TRICKS
     *  - "Smallest missing positive, O(1) space" => the answer is within [1, n+1]; use the array as the
     *    hash table via index = value - 1 (cyclic sort) or sign marking.
     *  - Cyclic-sort guard `a[a[i]-1] != a[i]` prevents infinite loops on duplicates.
     *  - Cyclic sort template solves: 268 Missing Number, 442 Find All Duplicates, 448 Find All Numbers
     *    Disappeared, 287 (without modification: Floyd), 645 Set Mismatch, 41.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2, 0}, {3, 4, -1, 1}, {7, 8, 9, 11, 12}, {}, {1}, {2, 1}, {1, 1}, {1, 2, 3}, {-1, -2}, {2, 2, 2, 2}, {0, 2, 2, 1, 1},
            {Integer.MAX_VALUE, Integer.MIN_VALUE, 1}, {4, 3, 2, 1}, {1000000, 1, 2, 3}};
        int[] e = {3, 2, 1, 1, 2, 3, 2, 4, 1, 1, 3, 2, 5, 4};
        for (int i = 0; i < t.length; i++) {
            ck("sorting", e[i], sorting(t[i]));
            ck("hashSet", e[i], hashSet(t[i]));
            ck("presenceArray", e[i], presenceArray(t[i]));
            ck("cyclicSort", e[i], cyclicSort(t[i]));
            ck("signMarking", e[i], signMarking(t[i]));
        }
        System.out.println("LC 41: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
