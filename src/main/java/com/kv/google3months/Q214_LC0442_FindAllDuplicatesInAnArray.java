package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q214 | LeetCode 442 - Find All Duplicates in an Array   [Medium]
 * Topics: Array, Hash Table, Sorting, In-place marking
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 442 - Find All Duplicates in an Array)
 *   https://leetcode.com/problems/find-all-duplicates-in-an-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums of length n where all the integers of nums are in the range [1, n] and each integer
 *   appears at most twice, return an array of all the integers that appears twice.
 *
 *   You must write an algorithm that runs in O(n) time and uses only constant auxiliary space, excluding the space needed
 *   to store the output
 *
 *   Example 1:
 *
 *   Input: nums = [4,3,2,7,8,2,3,1]
 *   Output: [2,3]
 *
 *   Example 2:
 *
 *   Input: nums = [1,1,2]
 *   Output: [1]
 *
 *   Example 3:
 *
 *   Input: nums = [1]
 *   Output: []
 *
 *   Constraints:
 *
 *   - n == nums.length
 *   - 1 <= n <= 10^5
 *   - 1 <= nums[i] <= n
 *   - Each element in nums appears once or twice.
 *
 * PROBLEM
 *   nums has n integers in the range [1, n]; each integer appears ONCE or TWICE. Return all integers that appear TWICE.
 *   Do it in O(n) time and O(1) extra space (the output does not count).
 *   [4,3,2,7,8,2,3,1] -> [2,3]      [1,1,2] -> [1]      [1] -> []
 *
 * STEP 1: RECOGNISE THE PATTERN  -- values in [1, n] are valid INDICES: use the array as its own hash set
 *   (the same trick as Q089 41 First Missing Positive and Q059 287 Find the Duplicate Number)
 *   - SIGN MARKING: for each value v, look at index |v| - 1. If nums[|v|-1] is already NEGATIVE, v was seen before =>
 *     duplicate. Otherwise negate it to mark "v seen". Always read with abs().
 *   - CYCLIC SORT: swap each value into its home slot (v at index v - 1); afterwards a slot whose value != index + 1
 *     holds a duplicate of the value it is "missing" - report nums[i] there.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 ; no duplicates ; every value duplicated (n even)
 *   - after sign marking the input array is MODIFIED (restore with abs if the caller needs it)
 *   - a value may be reported only once (it appears at most twice, so the second occurrence triggers the report)
 *   - cyclic sort must guard against infinite loops with duplicates: `nums[nums[i]-1] != nums[i]`
 */
public class Q214_LC0442_FindAllDuplicatesInAnArray {

    // APPROACH 1: HashSet of seen values.
    // Time O(n)   Space O(n)
    static List<Integer> hashSet(int[] nums) {
        Set<Integer> seen = new HashSet<>();
        List<Integer> res = new ArrayList<>();
        for (int x : nums) if (!seen.add(x)) res.add(x);
        return res;
    }

    // APPROACH 2: Sort and compare neighbours.
    // Time O(n log n)   Space O(1) / O(n)
    static List<Integer> sorting(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<Integer> res = new ArrayList<>();
        for (int i = 1; i < a.length; i++) if (a[i] == a[i - 1]) res.add(a[i]);
        return res;
    }

    // APPROACH 3 (OPTIMAL): Sign marking - negate nums[|v| - 1]; meeting an already negative cell = duplicate.
    // Time O(n)   Space O(1)
    static List<Integer> signMarking(int[] nums) {
        int[] a = nums.clone();
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < a.length; i++) {
            int idx = Math.abs(a[i]) - 1;
            if (a[idx] < 0) res.add(Math.abs(a[i]));
            else a[idx] = -a[idx];
        }
        return res;
    }

    // APPROACH 4 (OPTIMAL): Cyclic sort; every slot that did not receive its own value exposes a duplicate.
    // Time O(n)   Space O(1)
    static List<Integer> cyclicSort(int[] nums) {
        int[] a = nums.clone();
        for (int i = 0; i < a.length; i++)
            while (a[a[i] - 1] != a[i]) { int j = a[i] - 1, t = a[j]; a[j] = a[i]; a[i] = t; }
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < a.length; i++) if (a[i] != i + 1) res.add(a[i]);
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - "Values in [1, n] (or [0, n-1]) + find duplicates/missing with O(1) space" => treat value - 1 as an index:
     *    SIGN MARKING (negate the visited cell, read with abs) or CYCLIC SORT (swap to the home slot).
     *  - Sign marking template: idx = abs(a[i]) - 1; if (a[idx] < 0) -> seen before; else a[idx] = -a[idx].
     *  - The same 2 tools solve: 41 (Q089), 268 Missing Number, 448 Find All Numbers Disappeared, 645 Set Mismatch,
     *    287 (Q059; there the array may not be modified -> Floyd).
     */

    private static List<Integer> sorted(List<Integer> l) { List<Integer> c = new ArrayList<>(l); Collections.sort(c); return c; }

    public static void main(String[] args) {
        int[][] t = {{4, 3, 2, 7, 8, 2, 3, 1}, {1, 1, 2}, {1}, {1, 2, 3}, {2, 2}, {1, 1}, {3, 3, 1, 2, 2, 4}, {5, 4, 6, 7, 9, 3, 10, 9, 5, 6}};
        String[] e = {"[2, 3]", "[1]", "[]", "[]", "[2]", "[1]", "[2, 3]", "[5, 6, 9]"};
        for (int i = 0; i < t.length; i++) {
            int[] before = t[i].clone();
            ck("hashSet", e[i], sorted(hashSet(t[i])));
            ck("sorting", e[i], sorted(sorting(t[i])));
            ck("signMarking", e[i], sorted(signMarking(t[i])));
            if (Arrays.stream(t[i]).max().getAsInt() <= t[i].length) ck("cyclicSort", e[i], sorted(cyclicSort(t[i])));
            if (!Arrays.equals(before, t[i])) throw new AssertionError("input modified");
        }
        System.out.println("LC 442: all approaches passed");
    }

    private static void ck(String n, String e, List<Integer> g) { if (!e.equals(g.toString())) throw new AssertionError(n + " expected " + e + " got " + g); }
}
