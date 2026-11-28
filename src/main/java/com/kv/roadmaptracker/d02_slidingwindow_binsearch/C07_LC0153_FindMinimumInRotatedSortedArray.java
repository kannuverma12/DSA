package com.kv.roadmaptracker.d02_slidingwindow_binsearch;

// ROADMAP: Day 2 · Sliding window, binary search · Core 7 of 9

/**
 * =====================================================================================
 * Q081 | LeetCode 153 - Find Minimum in Rotated Sorted Array   [Medium]
 * Topics: Array, Binary Search
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 153 - Find Minimum in Rotated Sorted Array)
 *   https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Suppose an array of length n sorted in ascending order is rotated between 1 and n times. For example, the array nums =
 *   [0,1,2,4,5,6,7] might become:
 *
 *   - [4,5,6,7,0,1,2] if it was rotated 4 times.
 *   - [0,1,2,4,5,6,7] if it was rotated 7 times.
 *
 *   Notice that rotating an array [a[0], a[1], a[2], ..., a[n-1]] 1 time results in the array [a[n-1], a[0], a[1], a[2],
 *   ..., a[n-2]].
 *
 *   Given the sorted rotated array nums of unique elements, return the minimum element of this array.
 *
 *   You must write an algorithm that runs in O(log n) time.
 *
 *   Example 1:
 *
 *   Input: nums = [3,4,5,1,2]
 *   Output: 1
 *   Explanation: The original array was [1,2,3,4,5] rotated 3 times.
 *
 *   Example 2:
 *
 *   Input: nums = [4,5,6,7,0,1,2]
 *   Output: 0
 *   Explanation: The original array was [0,1,2,4,5,6,7] and it was rotated 4 times.
 *
 *   Example 3:
 *
 *   Input: nums = [11,13,15,17]
 *   Output: 11
 *   Explanation: The original array was [11,13,15,17] and it was rotated 4 times.
 *
 *   Constraints:
 *
 *   - n == nums.length
 *   - 1 <= n <= 5000
 *   - -5000 <= nums[i] <= 5000
 *   - All the integers of nums are unique.
 *   - nums is sorted and rotated between 1 and n times.
 *
 * PROBLEM
 *   A sorted array of UNIQUE values rotated 1..n times. Return the minimum in O(log n).
 *   [3,4,5,1,2] -> 1     [4,5,6,7,0,1,2] -> 0     [11,13,15,17] -> 11 (rotated n times = unchanged)
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   The minimum is the ROTATION POINT: the only index where a[i-1] > a[i]. Binary search can find it by
 *   comparing a[mid] with an END of the range:
 *       a[mid] > a[hi]  -> the drop is to the RIGHT of mid -> lo = mid + 1
 *       otherwise       -> mid could be the minimum itself -> hi = mid
 *   Compare against a[hi], not a[lo]: a[hi] works even when the array is not rotated.
 *
 * STEP 2: EDGE CASES
 *   - single element ; not rotated (min at index 0) ; rotated by n-1 (min at the end)
 *   - two elements
 *   - duplicates (LC 154): a[mid] == a[hi] gives no information -> hi-- (worst case O(n))
 */
public class C07_LC0153_FindMinimumInRotatedSortedArray {

    // APPROACH 1: Linear scan for the smallest.
    // Time O(n)   Space O(1)
    static int linear(int[] a) {
        int min = a[0];
        for (int x : a) min = Math.min(min, x);
        return min;
    }

    // APPROACH 2 (OPTIMAL): Binary search comparing mid with the right end.
    // Time O(log n)   Space O(1)
    static int binarySearchRight(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] > a[hi]) 
                lo = mid + 1; 
            else 
                hi = mid;
        }
        return a[lo];
    }

    // APPROACH 3: Binary search looking for the "drop" (a[mid] > a[mid+1]) with an early sorted-range exit.
    // Time O(log n)   Space O(1)
    static int binarySearchDrop(int[] a) {
        int lo = 0, hi = a.length - 1;
        if (a[lo] <= a[hi]) return a[lo];                       // already sorted: min is first
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (mid < a.length - 1 && a[mid] > a[mid + 1]) 
                return a[mid + 1];
            if (mid > 0 && a[mid - 1] > a[mid]) 
                return a[mid];
            if (a[mid] >= a[0]) 
                lo = mid + 1; 
            else 
                hi = mid - 1;
        }
        return a[0];
    }

    /*
     * TIPS & TRICKS
     *  - Minimum of a rotated array = the rotation point; compare mid against hi (robust) rather than lo.
     *  - `while (lo < hi)` with `hi = mid` keeps mid as a candidate; the answer is a[lo] at the end.
     *  - Duplicates: `else hi--` when a[mid] == a[hi] (154).
     *  - Q075 (Search in Rotated Sorted Array) can use this pivot, then a normal binary search.
     *  - Related: 33, 81, 154, 162 Find Peak, 852, 1095, 189 Rotate Array.
     */

    public static void main(String[] args) {
        int[][] t = {{3, 4, 5, 1, 2}, {4, 5, 6, 7, 0, 1, 2}, {11, 13, 15, 17}, {1}, {2, 1}, {1, 2}, {5, 1, 2, 3, 4}, {2, 3, 4, 5, 1}};
        int[] e = {1, 0, 11, 1, 1, 1, 1, 1};
        for (int i = 0; i < t.length; i++) {
            ck("linear", e[i], linear(t[i]));
            ck("binarySearchRight", e[i], binarySearchRight(t[i]));
            ck("binarySearchDrop", e[i], binarySearchDrop(t[i]));
        }
        for (int n = 1; n <= 12; n++)                           // exhaustive over all rotations
            for (int rot = 0; rot < n; rot++) {
                int[] arr = new int[n];
                for (int i = 0; i < n; i++) arr[(i + rot) % n] = i + 1;
                ck("exhaustive right", 1, binarySearchRight(arr));
                ck("exhaustive drop", 1, binarySearchDrop(arr));
            }
        System.out.println("LC 153: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
