package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Core 8 of 8

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q033 | LeetCode 84 - Largest Rectangle in Histogram   [Hard]
 * Topics: Array, Stack, Monotonic Stack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 84 - Largest Rectangle in Histogram)
 *   https://leetcode.com/problems/largest-rectangle-in-histogram/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of integers heights representing the histogram's bar height where the width of each bar is 1, return
 *   the area of the largest rectangle in the histogram.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: heights = [2,1,5,6,2,3]
 *   Output: 10
 *   Explanation: The above is a histogram where width of each bar is 1.
 *   The largest rectangle is shown in the red area, which has an area = 10 units.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: heights = [2,4]
 *   Output: 4
 *
 *   Constraints:
 *
 *   - 1 <= heights.length <= 10^5
 *   - 0 <= heights[i] <= 10^4
 *
 * PROBLEM
 *   Bars of width 1 with heights h[i]. Find the largest rectangle area inside the histogram.
 *   [2,1,5,6,2,3] -> 10 (bars 5 and 6, height 5, width 2)
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   The best rectangle has some bar i as its LIMITING (shortest) bar. For that bar, the rectangle
 *   extends to the nearest strictly SMALLER bar on the left and on the right:
 *        area(i) = h[i] * (rightSmaller(i) - leftSmaller(i) - 1)
 *   "Nearest smaller on each side" => MONOTONIC (increasing) STACK. Solve both sides in a single pass:
 *   when bar i pops bar t from the stack, i is t's right boundary and the new stack top is its left.
 *
 * STEP 2: EDGE CASES
 *   - one bar; all equal; strictly increasing (nothing pops until the end) / decreasing
 *   - zero heights ; empty array
 *   - flush the stack at the end (append a sentinel bar of height 0)
 *   - area up to 1e5 * 1e4 = 1e9 -> still int, but long is safer
 */
public class C08_LC0084_LargestRectangleInHistogram {

    // APPROACH 1: Brute force - for each bar, expand left and right while bars are >= its height.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] h) {
        int best = 0;
        for (int i = 0; i < h.length; i++) {
            int l = i, r = i;
            while (l > 0 && h[l - 1] >= h[i]) l--;
            while (r < h.length - 1 && h[r + 1] >= h[i]) r++;
            best = Math.max(best, h[i] * (r - l + 1));
        }
        return best;
    }

    // APPROACH 2: Divide and conquer - the tallest-limiting bar is the MINIMUM of the range.
    // Best rectangle = max(whole range with min height, left part, right part).
    // Time O(n log n) average, O(n^2) on sorted input   Space O(log n) .. O(n)
    static int divideAndConquer(int[] h) { return dc(h, 0, h.length - 1); }

    private static int dc(int[] h, int lo, int hi) {
        if (lo > hi) return 0;
        int minIdx = lo;
        for (int i = lo; i <= hi; i++) if (h[i] < h[minIdx]) minIdx = i;
        int whole = h[minIdx] * (hi - lo + 1);
        return Math.max(whole, Math.max(dc(h, lo, minIdx - 1), dc(h, minIdx + 1, hi)));
    }

    // APPROACH 3: Two passes computing leftSmaller[] / rightSmaller[] with a stack, then areas.
    // Time O(n)   Space O(n)
    static int twoPassStack(int[] h) {
        int n = h.length;
        int[] left = new int[n], right = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && h[st.peek()] >= h[i]) st.pop();
            left[i] = st.isEmpty() ? -1 : st.peek();
            st.push(i);
        }
        st.clear();
        for (int i = n - 1; i >= 0; i--) {
            while (!st.isEmpty() && h[st.peek()] >= h[i]) st.pop();
            right[i] = st.isEmpty() ? n : st.peek();
            st.push(i);
        }
        int best = 0;
        for (int i = 0; i < n; i++) best = Math.max(best, h[i] * (right[i] - left[i] - 1));
        return best;
    }

    // APPROACH 4 (OPTIMAL): Single pass monotonic stack with a sentinel 0 at the end.
    // When h[i] < h[top]: pop top; width spans from (new top + 1) to (i - 1).
    // Time O(n)   Space O(n)
    static int singlePassStack(int[] h) {
        Deque<Integer> st = new ArrayDeque<>();
        int best = 0, n = h.length;
        for (int i = 0; i <= n; i++) {
            int cur = i == n ? 0 : h[i];
            while (!st.isEmpty() && h[st.peek()] > cur) {
                int height = h[st.pop()];
                int width = st.isEmpty() ? i : i - st.peek() - 1;
                best = Math.max(best, height * width);
            }
            st.push(i);
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Largest rectangle / area limited by the minimum" => fix the MIN bar, find nearest smaller
     *    on both sides => monotonic increasing stack.
     *  - Width formula on pop: stack empty ? i : i - stack.peek() - 1.
     *  - Sentinel trick: treat index n as a bar of height 0 to flush everything.
     *  - Related: 85 Maximal Rectangle (run this per row), 42 Trapping Rain Water, 739, 496/503,
     *    907 Sum of Subarray Minimums, 1793 Maximum Score of a Good Subarray, 2104.
     */

    public static void main(String[] args) {
        int[][] t = {{2, 1, 5, 6, 2, 3}, {2, 4}, {1}, {0}, {2, 2, 2, 2}, {1, 2, 3, 4, 5}, {5, 4, 3, 2, 1}, {6, 2, 5, 4, 5, 1, 6}, {0, 9}};
        int[] e = {10, 4, 1, 0, 8, 9, 9, 12, 9};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("divideAndConquer", e[i], divideAndConquer(t[i]));
            ck("twoPassStack", e[i], twoPassStack(t[i]));
            ck("singlePassStack", e[i], singlePassStack(t[i]));
        }
        System.out.println("LC 84: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
