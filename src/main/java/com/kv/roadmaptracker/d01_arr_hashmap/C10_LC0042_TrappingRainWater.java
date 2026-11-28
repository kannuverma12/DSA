package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Core 10 of 10

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * LeetCode 42 - Trapping Rain Water   [Hard]
 * Topics: Array, Two Pointers, Dynamic Programming, Stack, Monotonic Stack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 42 - Trapping Rain Water)
 *   https://leetcode.com/problems/trapping-rain-water/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given n non-negative integers representing an elevation map where the width of each bar is 1, compute how much water
 *   it can trap after raining.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: height = [0,1,0,2,1,0,1,3,2,1,2,1]
 *   Output: 6
 *   Explanation: The above elevation map (black section) is represented by array [0,1,0,2,1,0,1,3,2,1,2,1]. In this case,
 *   6 units of rain water (blue section) are being trapped.
 *
 *   Example 2:
 *
 *   Input: height = [4,2,0,3,2,5]
 *   Output: 9
 *
 *   Constraints:
 *
 *   - n == height.length
 *   - 1 <= n <= 2 * 10^4
 *   - 0 <= height[i] <= 10^5
 *
 * PROBLEM
 *   height[i] = bar height (width 1). Compute how much water is trapped after raining.
 *   [0,1,0,2,1,0,1,3,2,1,2,1] -> 6
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   KEY FORMULA (everything derives from it): water above bar i =
 *        min(maxLeft(i), maxRight(i)) - height[i]      (never negative)
 *   i.e. water level = the SHORTER of the tallest walls on both sides.
 *   Four ways to evaluate it:
 *       brute force (scan both sides)  ->  precomputed prefix/suffix max  ->
 *       two pointers (only keep the smaller side's max)  ->  monotonic stack (fill layer by layer)
 *
 * STEP 2: EDGE CASES
 *   - fewer than 3 bars -> 0
 *   - strictly increasing / decreasing -> 0 (no basin)
 *   - flat plateau [3,3,3] -> 0
 *   - one deep valley, multiple valleys, equal-height walls
 */
public class C10_LC0042_TrappingRainWater {

    // APPROACH 1: Brute force - for each bar scan left and right for the max.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] h) {
        int total = 0;
        for (int i = 0; i < h.length; i++) {
            int l = 0, r = 0;
            for (int j = 0; j <= i; j++) l = Math.max(l, h[j]);
            for (int j = i; j < h.length; j++) r = Math.max(r, h[j]);
            total += Math.min(l, r) - h[i];
        }
        return total;
    }

    // APPROACH 2: DP - precompute maxLeft[] and maxRight[] arrays.
    // Time O(n)   Space O(n)
    static int dpArrays(int[] h) {
        int n = h.length;
        if (n == 0) return 0;
        int[] left = new int[n], right = new int[n];
        left[0] = h[0];
        for (int i = 1; i < n; i++) left[i] = Math.max(left[i - 1], h[i]);
        right[n - 1] = h[n - 1];
        for (int i = n - 2; i >= 0; i--) right[i] = Math.max(right[i + 1], h[i]);
        int total = 0;
        for (int i = 0; i < n; i++) total += Math.min(left[i], right[i]) - h[i];
        return total;
    }

    // APPROACH 3: Monotonic (decreasing) stack - count water in horizontal layers.
    // When a taller bar arrives, pop the valley bottom; the layer is bounded by the new top
    // of stack (left wall) and the current bar (right wall).
    // Time O(n) (each index pushed/popped once)   Space O(n)
    static int monotonicStack(int[] h) {
        Deque<Integer> st = new ArrayDeque<>();
        int total = 0;
        for (int i = 0; i < h.length; i++) {
            while (!st.isEmpty() && h[i] > h[st.peek()]) {
                int bottom = st.pop();
                if (st.isEmpty()) break;                     // no left wall
                int width = i - st.peek() - 1;
                int bounded = Math.min(h[i], h[st.peek()]) - h[bottom];
                total += width * bounded;
            }
            st.push(i);
        }
        return total;
    }

    // APPROACH 4 (OPTIMAL): Two pointers.
    // The side with the SMALLER current max decides the water level for its bar (the other
    // side is guaranteed to have a wall at least as tall). Move that pointer inward.
    // Time O(n)   Space O(1)
    static int twoPointers(int[] h) {
        int l = 0, r = h.length - 1, maxL = 0, maxR = 0, total = 0;
        while (l < r) {
            if (h[l] < h[r]) {
                if (h[l] >= maxL) maxL = h[l]; else total += maxL - h[l];
                l++;
            } else {
                if (h[r] >= maxR) maxR = h[r]; else total += maxR - h[r];
                r--;
            }
        }
        return total;
    }

    /*
     * TIPS & TRICKS
     *  - Burn into memory: water[i] = min(maxLeft, maxRight) - h[i].
     *  - Two pointers works because you only need the SMALLER of the two maxima; the larger
     *    one is irrelevant for the bar on the smaller side.
     *  - Interview ladder: brute (n^2) -> prefix/suffix arrays (n, n) -> two pointers (n, 1).
     *    Mention stack as the "layer" alternative.
     *  - Related: 11 Container With Most Water (two pointers, greedy), 84 Largest Rectangle
     *    in Histogram (monotonic stack), 407 Trapping Rain Water II (min-heap + BFS), 739.
     */

    public static void main(String[] args) {
        int[][] t = {{0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1}, {4, 2, 0, 3, 2, 5}, {}, {1}, {3, 3, 3}, {1, 2, 3, 4}, {4, 3, 2, 1}, {5, 0, 5}, {2, 0, 2}};
        int[] e = {6, 9, 0, 0, 0, 0, 0, 5, 2};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("dpArrays", e[i], dpArrays(t[i]));
            ck("monotonicStack", e[i], monotonicStack(t[i]));
            ck("twoPointers", e[i], twoPointers(t[i]));
        }
        System.out.println("LC 42: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
