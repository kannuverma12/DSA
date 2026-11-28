package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Core 7 of 10

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q199 | LeetCode 167 - Two Sum II - Input Array Is Sorted   [Medium]
 * Topics: Array, Two Pointers, Binary Search
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 167 - Two Sum II - Input Array Is Sorted)
 *   https://leetcode.com/problems/two-sum-ii-input-array-is-sorted/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 1-indexed array of integers numbers that is already sorted in non-decreasing order.
 *
 *   Find two numbers such that they add up to a specific target number. Let these two numbers be numbers[index_1] and
 *   numbers[index_2] where 1 <= index_1 < index_2 <= numbers.length.
 *
 *   Return the indices of the two numbers index_1 and index_2 as an integer array [index_1, index_2] of length 2.
 *
 *   The tests are generated such that there is exactly one solution. You may not use the same element twice.
 *
 *   Your solution must use only constant extra space.
 *
 *   Example 1:
 *
 *   Input: numbers = [2,7,11,15], target = 9
 *   Output: [1,2]
 *   Explanation: The sum of 2 and 7 is 9. Therefore, index1 = 1, index2 = 2. We return [1, 2].
 *
 *   Example 2:
 *
 *   Input: numbers = [2,3,4], target = 6
 *   Output: [1,3]
 *   Explanation: The sum of 2 and 4 is 6. Therefore index1 = 1, index2 = 3. We return [1, 3].
 *
 *   Example 3:
 *
 *   Input: numbers = [-1,0], target = -1
 *   Output: [1,2]
 *   Explanation: The sum of -1 and 0 is -1. Therefore index1 = 1, index2 = 2. We return [1, 2].
 *
 *   Constraints:
 *
 *   - 2 <= numbers.length <= 3 * 10^4
 *   - -1000 <= numbers[i] <= 1000
 *   - numbers is sorted in non-decreasing order.
 *   - -1000 <= target <= 1000
 *   - The tests are generated such that there is exactly one solution.
 *
 * PROBLEM
 *   `numbers` is sorted in non-decreasing order. Find two numbers that add up to `target` and return their 1-BASED
 *   indices [i, j] with i < j. Exactly one solution exists; you may not use the same element twice. Use O(1) extra space.
 *   [2,7,11,15], 9 -> [1,2]      [2,3,4], 6 -> [1,3]      [-1,0], -1 -> [1,2]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- sorted + pair sum => TWO POINTERS from the ends (the 3Sum building block, Q003)
 *   Put lo = 0, hi = n - 1.   sum < target -> lo++ (need a bigger number)   sum > target -> hi-- (need a smaller one)
 *   Each step discards one element that can no longer be part of an answer, so the pointers meet in O(n). Compared with
 *   the unsorted Two Sum (HashMap, O(n) space) the sortedness buys O(1) space.
 *   Alternative: for every i binary-search `target - numbers[i]` in the remaining suffix: O(n log n).
 *
 * STEP 2: EDGE CASES
 *   - negative numbers and zeros ; the two numbers equal ([3,3], 6) ; the answer at the extreme ends
 *   - answers are 1-indexed ; do not reuse the same index (lo < hi)
 *   - the sum can overflow int for large values - use long when constraints allow 10^9
 */
public class C07_LC0167_TwoSumIIInputArrayIsSorted {

    // APPROACH 1: Brute force - all pairs.
    // Time O(n^2)   Space O(1)
    static int[] bruteForce(int[] a, int target) {
        for (int i = 0; i < a.length; i++) 
            for (int j = i + 1; j < a.length; j++) 
                if (a[i] + a[j] == target) return new int[] {i + 1, j + 1};
        return new int[0];
    }

    // APPROACH 2: HashMap (works for unsorted input too, but uses O(n) space).
    // Time O(n)   Space O(n)
    static int[] hashMap(int[] a, int target) {
        Map<Integer, Integer> seen = new HashMap<>();
        for (int j = 0; j < a.length; j++) {
            Integer i = seen.get(target - a[j]);
            if (i != null) return new int[] {i + 1, j + 1};
            seen.put(a[j], j);
        }
        return new int[0];
    }

    // APPROACH 3: For each element, binary search its complement to the right.
    // Time O(n log n)   Space O(1)
    static int[] binarySearch(int[] a, int target) {
        for (int i = 0; i < a.length; i++) {
            int lo = i + 1, hi = a.length - 1, need = target - a[i];
            while (lo <= hi) {
                int mid = lo + (hi - lo) / 2;
                if (a[mid] == need) return new int[] {i + 1, mid + 1};
                if (a[mid] < need) lo = mid + 1; else hi = mid - 1;
            }
        }
        return new int[0];
    }

    // APPROACH 4 (OPTIMAL): Two pointers from both ends.
    // Time O(n)   Space O(1)
    static int[] twoPointers(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            long sum = (long) a[lo] + a[hi];
            if (sum == target) return new int[] {lo + 1, hi + 1};
            if (sum < target) lo++; else hi--;
        }
        return new int[0];
    }

    /*
     * TIPS & TRICKS
     *  - Sorted + "find a pair with property" => two pointers from the ends; move the pointer whose value must change.
     *    Extends to 3Sum (Q003), 4Sum (Q245 18), 11 Container With Most Water (Q022), 16 3Sum Closest (Q239), 977.
     *  - Why correct: if a[lo] + a[hi] < target, a[lo] is too small for EVERY remaining hi' <= hi, so discard it.
     *  - Return 1-based indices as the problem requires (read the statement twice).
     *  - Related: 1 Two Sum (Q-list 1, HashMap), 653 Two Sum IV - BST (inorder + two pointers), 15, 170 Two Sum III.
     */

    public static void main(String[] args) {
        int[][] a = {{2, 7, 11, 15}, {2, 3, 4}, {-1, 0}, {3, 3}, {1, 2, 3, 4, 4, 9, 56, 90}, {-5, -3, 0, 2, 8}, {0, 0, 3, 4}, {5, 25, 75}};
        int[] target = {9, 6, -1, 6, 8, -8, 0, 100};
        int[][] e = {{1, 2}, {1, 3}, {1, 2}, {1, 2}, {4, 5}, {1, 2}, {1, 2}, {2, 3}};
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(a[i], target[i]));
            ck("hashMap", e[i], hashMap(a[i], target[i]));
            ck("binarySearch", e[i], binarySearch(a[i], target[i]));
            ck("twoPointers", e[i], twoPointers(a[i], target[i]));
        }
        System.out.println("LC 167: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
