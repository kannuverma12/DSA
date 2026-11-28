package com.kv.roadmaptracker.d02_slidingwindow_binsearch;

// ROADMAP: Day 2 · Sliding window, binary search · Core 5 of 9

import java.util.Arrays;

/**
 * =====================================================================================
 * Q046 | LeetCode 34 - Find First and Last Position of Element in Sorted Array   [Medium]
 * Topics: Array, Binary Search
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 34 - Find First and Last Position of Element in Sorted Array)
 *   https://leetcode.com/problems/find-first-and-last-position-of-element-in-sorted-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of integers nums sorted in non-decreasing order, find the starting and ending position of a given
 *   target value.
 *
 *   If target is not found in the array, return [-1, -1].
 *
 *   You must write an algorithm with O(log n) runtime complexity.
 *
 *   Example 1:
 *
 *   Input: nums = [5,7,7,8,8,10], target = 8
 *   Output: [3,4]
 *
 *   Example 2:
 *
 *   Input: nums = [5,7,7,8,8,10], target = 6
 *   Output: [-1,-1]
 *
 *   Example 3:
 *
 *   Input: nums = [], target = 0
 *   Output: [-1,-1]
 *
 *   Constraints:
 *
 *   - 0 <= nums.length <= 10^5
 *   - -10^9 <= nums[i] <= 10^9
 *   - nums is a non-decreasing array.
 *   - -10^9 <= target <= 10^9
 *
 * PROBLEM
 *   Sorted (non-decreasing) nums, target. Return [firstIndex, lastIndex] of target or [-1, -1].
 *   Must run in O(log n).   [5,7,7,8,8,10], 8 -> [3,4]      target absent -> [-1,-1]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- LOWER BOUND / UPPER BOUND
 *   Two classic binary searches:
 *     lowerBound(x) = first index with nums[i] >= x
 *     upperBound(x) = first index with nums[i] >  x
 *   first = lowerBound(target) (valid if nums[first] == target); last = upperBound(target) - 1.
 *   The generic template "find the first index where predicate becomes true" solves a huge family.
 *
 * STEP 2: EDGE CASES
 *   - empty array ; single element (match / no match)
 *   - target smaller than all / larger than all (index out of range after the search!)
 *   - all elements equal to target
 *   - duplicates at the array edges
 *   - infinite loop from lo = mid when using lo < hi: use hi = mid / lo = mid + 1 for "first true"
 */
public class C05_LC0034_FindFirstAndLastPositionInSortedArray {

    // APPROACH 1: Linear scan.
    // Time O(n)   Space O(1) - violates the O(log n) requirement.
    static int[] linear(int[] a, int target) {
        int first = -1, last = -1;
        for (int i = 0; i < a.length; i++) if (a[i] == target) { if (first == -1) first = i; last = i; }
        return new int[] {first, last};
    }

    // APPROACH 2: Find ANY occurrence by binary search, then expand outwards.
    // Time O(log n + k) where k = number of duplicates (O(n) worst case)   Space O(1)
    static int[] binaryThenExpand(int[] a, int target) {
        int lo = 0, hi = a.length - 1, hit = -1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == target) { hit = mid; break; }
            if (a[mid] < target) lo = mid + 1; else hi = mid - 1;
        }
        if (hit == -1) return new int[] {-1, -1};
        int l = hit, r = hit;
        while (l > 0 && a[l - 1] == target) l--;
        while (r < a.length - 1 && a[r + 1] == target) r++;
        return new int[] {l, r};
    }

    // APPROACH 3 (OPTIMAL, cleanest): lowerBound and upperBound.
    // Time O(log n)   Space O(1)
    static int[] lowerUpperBound(int[] a, int target) {
        int first = lowerBound(a, target);
        if (first == a.length || a[first] != target) return new int[] {-1, -1};
        return new int[] {first, lowerBound(a, (long) target + 1) - 1};   // long: target+1 can overflow int
    }

    // first index i in [0, n] with a[i] >= x
    private static int lowerBound(int[] a, long x) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] >= x) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    // APPROACH 4: One parametrised search - `findFirst` flag decides which way to continue on a hit.
    // Time O(log n)   Space O(1)
    static int[] singleSearchTwice(int[] a, int target) {
        return new int[] {search(a, target, true), search(a, target, false)};
    }

    private static int search(int[] a, int target, boolean findFirst) {
        int lo = 0, hi = a.length - 1, ans = -1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == target) {
                ans = mid;
                if (findFirst) hi = mid - 1; else lo = mid + 1;          // keep looking on one side
            } else if (a[mid] < target) lo = mid + 1;
            else hi = mid - 1;
        }
        return ans;
    }

    /*
     * TIPS & TRICKS
     *  - Memorise the "first true" template:  lo=0, hi=n; while(lo<hi){mid=lo+(hi-lo)/2; if(pred(mid)) hi=mid; else lo=mid+1;} return lo;
     *  - first position of x = lowerBound(x); last position of x = lowerBound(x+1) - 1 (or upperBound-1).
     *  - Count of x in a sorted array = upperBound(x) - lowerBound(x).
     *  - Java: Arrays.binarySearch gives AN index, not first/last - do not rely on it with duplicates.
     *  - Related: 35 Search Insert Position, 704, 33/81/153 (rotated), 162 Peak, 275 H-Index II, 744, 69.
     */

    public static void main(String[] args) {
        int[][] a = {{5, 7, 7, 8, 8, 10}, {5, 7, 7, 8, 8, 10}, {}, {1}, {1}, {2, 2, 2, 2}, {1, 2, 3, 4}, {1, 3, 3, 3, 5}, {Integer.MAX_VALUE, Integer.MAX_VALUE}};
        int[] t = {8, 6, 0, 1, 0, 2, 4, 3, Integer.MAX_VALUE};
        int[][] e = {{3, 4}, {-1, -1}, {-1, -1}, {0, 0}, {-1, -1}, {0, 3}, {3, 3}, {1, 3}, {0, 1}};
        for (int i = 0; i < a.length; i++) {
            ck("linear", e[i], linear(a[i], t[i]));
            ck("binaryThenExpand", e[i], binaryThenExpand(a[i], t[i]));
            ck("lowerUpperBound", e[i], lowerUpperBound(a[i], t[i]));
            ck("singleSearchTwice", e[i], singleSearchTwice(a[i], t[i]));
        }
        System.out.println("LC 34: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
