package com.kv.roadmaptracker.d02_slidingwindow_binsearch;

// ROADMAP: Day 2 · Sliding window, binary search · Core 1 of 9

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 704 - Binary Search   [Easy]
 * Topics: Array, Binary Search
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/binary-search/)
 *   Given a sorted array of DISTINCT integers and a target, return the target's index, or -1
 *   if it is absent. Your algorithm must run in O(log n).
 *     [-1,0,3,5,9,12], 9 -> 4        [-1,0,3,5,9,12], 2 -> -1
 *   Constraints: 1 <= n <= 10^4.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the template every binary-search problem reuses
 *   Sorted + O(log n) => halve the search space each step.
 *   Learn ONE template well: LOWER BOUND = first index i with a[i] >= target, on [lo, hi).
 *   Exact search = lower bound, then check that the found element equals the target.
 *
 * EDGE CASES
 *   - target smaller than all / larger than all
 *   - n = 1
 *   - mid = (lo + hi) / 2 overflows for huge indices: use lo + (hi - lo) / 2
 *
 * TIPS
 *   - Two common styles: closed [lo, hi] with while (lo <= hi), or half-open [lo, hi) with
 *     while (lo < hi). Pick one, never mix them in one function.
 *   - The lower-bound template directly solves LC 34, 35, 278, and "binary search on the answer".
 */
public class C01_LC0704_BinarySearch {

    /** Approach 1 - linear scan. Time O(n), Space O(1). */
    static int linear(int[] a, int t) {
        for (int i = 0; i < a.length; i++) if (a[i] == t) return i;
        return -1;
    }

    /** Approach 2 - classic closed interval [lo, hi]. Time O(log n), Space O(1). */
    static int closed(int[] a, int t) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] == t) return mid;
            if (a[mid] < t) lo = mid + 1; else hi = mid - 1;
        }
        return -1;
    }

    /** Approach 3 - lower bound on [lo, hi) (the reusable template). Time O(log n), Space O(1). */
    static int lowerBound(int[] a, int t) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] >= t) hi = mid; else lo = mid + 1;
        }
        return (lo < a.length && a[lo] == t) ? lo : -1;
    }

    public static void main(String[] args) {
        int[] ex = {-1, 0, 3, 5, 9, 12};
        check(ex, 9, 4);
        check(ex, 2, -1);
        Random rnd = new Random(4);
        for (int k = 0; k < 3000; k++) {
            int n = 1 + rnd.nextInt(15);
            int[] a = rnd.ints(-50, 50).distinct().limit(n).toArray();
            Arrays.sort(a);
            int t = rnd.nextInt(110) - 55;
            check(a, t, linear(a, t));
        }
        System.out.println("LC 704: all approaches passed");
    }

    private static void check(int[] a, int t, int exp) {
        if (linear(a, t) != exp || closed(a, t) != exp || lowerBound(a, t) != exp)
            throw new AssertionError(Arrays.toString(a) + " t=" + t);
    }
}
