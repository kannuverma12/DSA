package com.kv.roadmaptracker.d02_slidingwindow_binsearch;

// ROADMAP: Day 2 · Sliding window, binary search · Core 6 of 9

/**
 * =====================================================================================
 * Q075 | LeetCode 33 - Search in Rotated Sorted Array   [Medium]
 * Topics: Array, Binary Search
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 33 - Search in Rotated Sorted Array)
 *   https://leetcode.com/problems/search-in-rotated-sorted-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There is an integer array nums sorted in ascending order (with distinct values).
 *
 *   Prior to being passed to your function, nums is possibly left rotated at an unknown index k (1 <= k < nums.length)
 *   such that the resulting array is [nums[k], nums[k+1], ..., nums[n-1], nums[0], nums[1], ..., nums[k-1]] (0-indexed).
 *   For example, [0,1,2,4,5,6,7] might be left rotated by 3 indices and become [4,5,6,7,0,1,2].
 *
 *   Given the array nums after the possible rotation and an integer target, return the index of target if it is in nums,
 *   or -1 if it is not in nums.
 *
 *   You must write an algorithm with O(log n) runtime complexity.
 *
 *   Example 1:
 *
 *   Input: nums = [4,5,6,7,0,1,2], target = 0
 *   Output: 4
 *
 *   Example 2:
 *
 *   Input: nums = [4,5,6,7,0,1,2], target = 3
 *   Output: -1
 *
 *   Example 3:
 *
 *   Input: nums = [1], target = 0
 *   Output: -1
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 5000
 *   - -10^4 <= nums[i] <= 10^4
 *   - All values of nums are unique.
 *   - nums is an ascending array that is possibly rotated.
 *   - -10^4 <= target <= 10^4
 *
 * PROBLEM
 *   A sorted array of DISTINCT values was rotated at an unknown pivot ([0,1,2,4,5,6,7] -> [4,5,6,7,0,1,2]).
 *   Return the index of target or -1 in O(log n).
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Rotated sorted = two sorted runs. At ANY mid, at least ONE of [lo, mid] / [mid, hi] is fully sorted.
 *   Identify the sorted half (a[lo] <= a[mid] => left half sorted), then test whether target lies inside
 *   that sorted half's range; if yes search it, otherwise search the other half.
 *   Alternative: first find the pivot (min element, Q080 / LC 153), then binary search the proper side
 *   (or treat the array as virtually un-rotated using (mid + pivot) % n).
 *
 * STEP 2: EDGE CASES
 *   - not rotated at all ; rotated by n-1 ; single element ; two elements ([3,1], target 1)
 *   - target at the pivot boundary (first / last element)
 *   - use `a[lo] <= a[mid]` (with equality) so a single-element left half counts as sorted
 *   - DUPLICATES (LC 81) break the "which half is sorted" test: a[lo] == a[mid] == a[hi] - shrink both ends
 */
public class C06_LC0033_SearchInRotatedSortedArray {

    // APPROACH 1: Linear scan.
    // Time O(n)   Space O(1)
    static int linear(int[] a, int target) {
        for (int i = 0; i < a.length; i++) if (a[i] == target) return i;
        return -1;
    }

    // APPROACH 2: Find the pivot (index of the minimum) with binary search, then search the right part.
    // Time O(log n)   Space O(1)   (two binary searches)
    static int pivotThenSearch(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {                                       // find the index of the smallest element
            int mid = lo + (hi - lo) / 2;
            if (a[mid] > a[hi]) lo = mid + 1; else hi = mid;
        }
        int pivot = lo;
        lo = 0;
        hi = a.length - 1;
        if (target >= a[pivot] && target <= a[hi]) lo = pivot; else hi = pivot - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == target) return mid;
            if (a[mid] < target) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }

    // APPROACH 3 (OPTIMAL, one pass): Binary search deciding which half is sorted.
    // Time O(log n)   Space O(1)
    static int onePass(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == target) return mid;
            if (a[lo] <= a[mid]) {                              // left half [lo, mid] is sorted
                if (a[lo] <= target && target < a[mid]) 
                    hi = mid - 1; 
                else 
                    lo = mid + 1;
            } else {                                            // right half [mid, hi] is sorted
                if (a[mid] < target && target <= a[hi]) 
                    lo = mid + 1; 
                else 
                    hi = mid - 1;
            }
        }
        return -1;
    }

    /*
     * TIPS & TRICKS
     *  - Rotated array => "one half is always sorted". Test that half's range to pick a side.
     *  - Use `<=` in `a[lo] <= a[mid]` (handles lo == mid) and strict `<` on the mid side of the range test
     *    (mid itself was already compared).
     *  - Duplicates (81): when a[lo] == a[mid] == a[hi] you cannot decide -> lo++, hi-- (worst case O(n)).
     *  - Related: 153/154 Find Minimum in Rotated, 81, 34, 704, 162, 852, 1095, 1539, 540.
     */

    public static void main(String[] args) {
        int[][] a = {{4, 5, 6, 7, 0, 1, 2}, {4, 5, 6, 7, 0, 1, 2}, {1}, {1}, {3, 1}, {3, 1}, {1, 3}, {5, 1, 3}, {1, 2, 3, 4, 5}, {2, 3, 4, 5, 1}, {6, 7, 1, 2, 3, 4, 5}};
        int[] t = {0, 3, 0, 1, 1, 3, 3, 5, 5, 1, 6};
        for (int i = 0; i < a.length; i++) {
            int e = linear(a[i], t[i]);
            ck("pivotThenSearch", e, pivotThenSearch(a[i], t[i]));
            ck("onePass", e, onePass(a[i], t[i]));
        }
        // exhaustive: every rotation of 0..9 and every target in -1..10
        for (int n = 1; n <= 10; n++) {
            for (int rot = 0; rot < n; rot++) {
                int[] arr = new int[n];
                for (int i = 0; i < n; i++) arr[(i + rot) % n] = i;
                for (int target = -1; target <= n; target++) {
                    ck("exhaustive pivot", linear(arr, target), pivotThenSearch(arr, target));
                    ck("exhaustive onePass", linear(arr, target), onePass(arr, target));
                }
            }
        }
        System.out.println("LC 33: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
