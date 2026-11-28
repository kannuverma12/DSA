package com.kv.roadmaptracker.d02_slidingwindow_binsearch;

// ROADMAP: Day 2 · Sliding window, binary search · Core 8 of 9

/**
 * =====================================================================================
 * Q069 | LeetCode 162 - Find Peak Element   [Medium]
 * Topics: Array, Binary Search
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 162 - Find Peak Element)
 *   https://leetcode.com/problems/find-peak-element/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A peak element is an element that is strictly greater than its neighbors.
 *
 *   Given a 0-indexed integer array nums, find a peak element, and return its index. If the array contains multiple peaks,
 *   return the index to any of the peaks.
 *
 *   You may imagine that nums[-1] = nums[n] = -∞. In other words, an element is always considered to be strictly greater
 *   than a neighbor that is outside the array.
 *
 *   You must write an algorithm that runs in O(log n) time.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3,1]
 *   Output: 2
 *   Explanation: 3 is a peak element and your function should return the index number 2.
 *
 *   Example 2:
 *
 *   Input: nums = [1,2,1,3,5,6,4]
 *   Output: 5
 *   Explanation: Your function can return either index number 1 where the peak element is 2, or index number 5 where the
 *   peak element is 6.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 1000
 *   - -2^31 <= nums[i] <= 2^31 - 1
 *   - nums[i] != nums[i + 1] for all valid i.
 *
 * PROBLEM
 *   A peak is an element strictly greater than its neighbours (nums[-1] = nums[n] = -infinity).
 *   Return the index of ANY peak. Adjacent elements are never equal. Required: O(log n).
 *   [1,2,3,1] -> 2     [1,2,1,3,5,6,4] -> 1 or 5
 *
 * STEP 1: RECOGNISE THE PATTERN  -- binary search WITHOUT a sorted array
 *   Binary search needs a property that lets you discard half. Here: look at the SLOPE at mid.
 *       nums[mid] < nums[mid+1]  -> we are climbing; a peak MUST exist to the right (the array ends in
 *                                   -infinity, so it has to come down eventually)
 *       otherwise                -> a peak exists at mid or to its left
 *   Keep the half that is guaranteed to contain a peak. Invariant: [lo, hi] always contains a peak.
 *
 * STEP 2: EDGE CASES
 *   - single element -> index 0 ; two elements -> index of the larger
 *   - strictly increasing -> last index ; strictly decreasing -> 0
 *   - peak at either boundary (the -infinity convention)
 *   - never read nums[mid+1] when mid == n-1: loop `while (lo < hi)` guarantees mid < hi
 */
public class C08_LC0162_FindPeakElement {

    // APPROACH 1: Linear scan - first index that is bigger than its right neighbour.
    // Time O(n)   Space O(1)
    static int linear(int[] a) {
        for (int i = 0; i < a.length - 1; i++) 
            if (a[i] > a[i + 1]) 
                return i;
        return a.length - 1;
    }

    // APPROACH 2: Recursive binary search on the slope.
    // Time O(log n)   Space O(log n)
    static int recursive(int[] a) { 
        return search(a, 0, a.length - 1); }

    private static int search(int[] a, int lo, int hi) {
        if (lo == hi) return lo;
        int mid = lo + (hi - lo) / 2;
        return a[mid] < a[mid + 1] ? search(a, mid + 1, hi) : search(a, lo, mid);
    }

    // APPROACH 3 (OPTIMAL): Iterative binary search on the slope.
    // Time O(log n)   Space O(1)
    static int iterative(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] < a[mid + 1]) lo = mid + 1; else hi = mid;
        }
        return lo;
    }

    /*
     * TIPS & TRICKS
     *  - Binary search works whenever you can name a side that MUST contain the answer - sortedness is
     *    not required. Compare with a neighbour to read the slope.
     *  - `while (lo < hi)` + `hi = mid` (not mid - 1) avoids out-of-range reads of mid + 1.
     *  - Mountain-array family: 852 Peak Index in a Mountain Array, 1095 Find in Mountain Array,
     *    153 Min in Rotated, 33 Search in Rotated, 1901 Find a Peak Element II (2D).
     */

    static boolean isPeak(int[] a, int i) {
        long l = i == 0 ? Long.MIN_VALUE : a[i - 1], r = i == a.length - 1 ? Long.MIN_VALUE : a[i + 1];
        return a[i] > l && a[i] > r;
    }

    public static void main(String[] args) {
        int[][] t = {{1, 2, 3, 1}, {1, 2, 1, 3, 5, 6, 4}, {1}, {1, 2}, {2, 1}, {1, 2, 3, 4, 5}, {5, 4, 3, 2, 1}, {1, 3, 2, 4, 3, 5, 4},
            {3, 4, 3, 2, 1}, {Integer.MIN_VALUE, Integer.MIN_VALUE + 1}};
        for (int[] a : t) {
            if (!isPeak(a, linear(a))) throw new AssertionError("linear");
            if (!isPeak(a, recursive(a))) throw new AssertionError("recursive");
            if (!isPeak(a, iterative(a))) throw new AssertionError("iterative");
        }
        System.out.println("LC 162: all approaches passed");
    }
}
